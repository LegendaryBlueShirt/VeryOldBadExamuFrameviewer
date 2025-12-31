package Util;

import java.awt.Composite;
import java.awt.CompositeContext;
import java.awt.RenderingHints;
import java.awt.image.ColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;

public class ColorizeComposite implements Composite,CompositeContext{
	private static ColorizeComposite singleton = new ColorizeComposite();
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
	private ColorizeComposite()
	{
	}
	public static Composite getInstance(int multiplier)
	{
		singleton.multiplier[0] = (multiplier>>24)&0xff;
		singleton.multiplier[1] = (multiplier>>16)&0xff;
		singleton.multiplier[2] = (multiplier>>8)&0xff;
		singleton.multiplier[3] = (multiplier>>0)&0xff;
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
							ddata[n] = color(srcColorModel.getRGB(bdata[n]),ddata[n]);
					}
				}
				else if(bands == 4)
				{
					for(int n = 0;n < width*4;n+=4)
					{
						ddata[n/4] = color(bdata,n,ddata[n/4]);
					}
				}
				break;
			case DataBuffer.TYPE_INT:
				src.getDataElements(minx, miny+y, width, 1, idata);
				for(int n = 0;n < idata.length;n++)
				{
					ddata[n] = color(idata[n],ddata[n]);
				}
				break;
		}
		dstOut.setDataElements(minx, miny+y, width, 1, ddata);
		}
	}
	public int color(int s1,int s2)
	{
		int returnval=0;
		double alpha = multiplier[0]/255.0;
		
		if((s1 & mask[0]) == 0)
			return s2;
		else if(alpha == 0)
			return s2;
		else
			returnval |= mask[0];
		
		double mult = (multiplier[1]/255.0) * ((s1 & mask[1])>>16);

		double d =  mult * alpha + ((s2 & mask[1])>>16) * (1.0-alpha);
		int t = (int) d;
		returnval |= (t<<16); 

		mult = (multiplier[2]/255.0) * ((s1 & mask[2])>>8);
		d = mult * alpha + ((s2 & mask[2])>>8) * (1.0-alpha);
		t = (int) d;
		returnval |= (t<<8); 
		
		mult = (multiplier[3]/255.0) * (s1 & mask[3]);
		d = mult * alpha + (s2 & mask[3]) * (1.0-alpha);
		t = (int) d;
		returnval |= t;
		
		return returnval;
	}
	public int color(byte[] s1,int offset,int s2)
	{
		int returnval=0;
		double alpha = multiplier[0]/255.0;
		
		if(s1[offset+3] == 0)
			return s2;
		else if(alpha == 0)
			return s2;
		else
			returnval |= mask[0];
		
		double mult = (multiplier[1]/255.0) * (s1[offset+0]&0xFF);//*alpha;
		double d =  mult * alpha + ((s2 & mask[1])>>16) * (1.0-alpha);
		int t = (int) d;
		t = t<<16;
		returnval |= t; 

		mult = (multiplier[2]/255.0) * (s1[offset+1]&0xFF);//*alpha;
		d = mult * alpha + ((s2 & mask[2])>>8) * (1.0-alpha); 
		t = (int) d;
		t = t<<8;
		returnval |= t; 

		mult = (multiplier[3]/255.0) * (s1[offset+2]&0xFF);//*alpha;
		d = mult * alpha + (s2 & mask[3]) * (1.0-alpha); 
		t = (int) d;
		returnval |= t;
		
		return returnval;
	}
} 
