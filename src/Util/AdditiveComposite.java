package Util;

import java.awt.Composite;
import java.awt.CompositeContext;
import java.awt.RenderingHints;
import java.awt.image.ColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;

public class AdditiveComposite implements Composite,CompositeContext{
	private static AdditiveComposite singleton = new AdditiveComposite();
	//Alpha, Red, Green, Blue
	final int[] mask = {0xff000000,0xff0000,0xff00,0xff};
	ColorModel srcColorModel;
	ColorModel dstColorModel;
	byte[] bdata = new byte[4096];
	int[] ddata = new int[1024];
	int[] idata = new int[1024];
	int[] multiplier = {0xff,0xff,0xff,0xff};
	public CompositeContext createContext(ColorModel srcColorModel, ColorModel dstColorModel, RenderingHints arg2)
		{
			this.srcColorModel = srcColorModel;
			this.dstColorModel = dstColorModel;
			return this;
		}
	private AdditiveComposite()
	{
	}
	public static Composite getInstance(int multiplier)
	{
		singleton.multiplier[0] = (multiplier>>0)&0xff;
		singleton.multiplier[1] = (multiplier>>8)&0xff;
		singleton.multiplier[2] = (multiplier>>16)&0xff;
		singleton.multiplier[3] = (multiplier>>24)&0xff;
		return singleton;			
	}
	public void dispose(){
	}
	public void compose(Raster src, Raster dstIn, WritableRaster dstOut)
	{
		// Get the source pixels
		int minx = dstIn.getMinX();
		int miny = dstIn.getMinY();
		int width = dstIn.getWidth();
		int height = dstIn.getHeight();
		for(int y = 0;y < height;y++)
		{
			dstIn.getDataElements(minx, miny+y, width, 1, ddata);
		switch(src.getTransferType())
		{
			case DataBuffer.TYPE_BYTE:
				int bands = src.getNumBands();
				src.getDataElements(minx, miny+y, width, 1, bdata);
				if(bands == 1)
				{				
					for(int n = 0;n < width;n++)
					{
						if(bdata[n] != 0)
							ddata[n] = add(srcColorModel.getRGB(bdata[n]),ddata[n]);
					}
				}
				else if(bands == 4)
				{
					for(int n = 0;n < width*4;n+=4)
					{
						ddata[n/4] = add(bdata,n,ddata[n/4]);
					}
				}
				break;
			case DataBuffer.TYPE_INT:
				src.getDataElements(minx, miny+y, width, 1, idata);
				for(int n = 0;n < idata.length;n++)
				{
					ddata[n] = add(idata[n],ddata[n]);
				}
				break;
		}
		dstOut.setDataElements(minx, miny+y, width, 1, ddata);
		}
	}
	public int add(int s1,int s2)
	{
		int returnval=0;
		
		int total = s1& (mask[1]|mask[2]|mask[3]);
		
		if((s1 & mask[0]) == 0)
			return s2;
		else if(total == 0)
			return s2;
		else 
			returnval |= mask[0];
		
		int t =  (s1 & mask[1]) + (s2 & mask[1]); 
		if(t > mask[1]) t = mask[1]; 
		returnval |= t; 

		t = (s1 & mask[2]) + (s2 & mask[2]); 
		if(t > mask[2]) t = mask[2];  
		returnval |= t; 
		

		t = (s1 & mask[3]) + (s2 & mask[3]); 
		if(t > mask[3]) t = mask[3]; 
		returnval |= t;
		
		return returnval;
	}
	public int add(byte[] s1,int offset,int s2)
	{
		int returnval=0;
		int total = ((s1[offset+0]&0xff) + (s1[offset+1]&0xff) + (s1[offset+2]&0xff));
		if(s1[offset+3] == 0)
			return s2;
		else if(total == 0)
			return s2;
		else
			returnval |= mask[0];
		
		int t = ((s1[offset+0]&0xFF)<<16) + (s2 & mask[1]); 
		if(t > mask[1]) t = mask[1]; 
		returnval |= t; 

		t = ((s1[offset+1]&0xFF)<<8) + (s2 & mask[2]); 
		if(t > mask[2]) t = mask[2]; 
		returnval |= t; 

		t =  (s1[offset+2]&0xFF) + (s2 & mask[3]); 
		if(t > mask[3]) t = mask[3]; 
		returnval |= t;
		
		return returnval;
	}
} 
