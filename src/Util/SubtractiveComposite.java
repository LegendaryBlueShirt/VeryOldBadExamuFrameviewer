package Util;

	import java.awt.Composite;
	import java.awt.CompositeContext;
	import java.awt.RenderingHints;
	import java.awt.image.ColorModel;
	import java.awt.image.DataBuffer;
	import java.awt.image.Raster;
	import java.awt.image.WritableRaster;

	public class SubtractiveComposite implements Composite,CompositeContext{
		private static SubtractiveComposite singleton = new SubtractiveComposite();
		//Alpha, Red, Green, Blue
		final int[] mask = {0xff000000,0xff0000,0xff00,0xff};
		ColorModel srcColorModel;
		ColorModel dstColorModel;
		byte[] bdata = new byte[4096];
		int[] ddata = new int[1024];
		int[] idata = new int[1024];
		private SubtractiveComposite()
		{
		}
		public static Composite getInstance()
		{
			return singleton;			
		}
		public CompositeContext createContext(ColorModel srcColorModel, ColorModel dstColorModel, RenderingHints arg2)
			{
				this.srcColorModel = srcColorModel;
				this.dstColorModel = dstColorModel;
				return this;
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
							ddata[n] = sub(srcColorModel.getRGB(bdata[n]),ddata[n]);
						}
					}
					else if(bands == 4)
					{
						for(int n = 0;n < width*4;n+=4)
						{
							ddata[n/4] = sub(bdata,n,ddata[n/4]);
						}
					}
					break;
				case DataBuffer.TYPE_INT:
					src.getDataElements(minx, miny+y, width, 1, idata);
					for(int n = 0;n < width;n++)
					{
						ddata[n] = sub(idata[n],ddata[n]);
					}
					break;
			}
			dstOut.setDataElements(minx, miny+y, width, 1, ddata);
			}
		}
		public int sub(int s1,int s2)
		{
			int returnval=0;
			if((s1 & mask[0]) == 0)
				return s2;
			else
				returnval |= mask[0];
			int t = (s1 & mask[1]) + (s2 & mask[1])-256; 
			if(t > 0) returnval |= t; 

			t = (s1 & mask[2]) + (s2 & mask[2])-256; 
			if(t > 0) returnval |= t; 

			t = (s1 & mask[3]) + (s2 & mask[3])-256; 
			if(t > 0) returnval |= t;
			
			return returnval;
		}
		public int sub(byte[] s1,int offset,int s2)
		{
			int returnval=0;
			if(s1[offset+3] == 0)
				return s2;
			else
				returnval |= mask[0];
			
			int t = ((s1[offset+0]&0xFF)<<16) + (s2 & mask[1])-(256<<16); 
			if(t > 0) returnval |= t;

			t = ((s1[offset+1]&0xFF)<<8) + (s2 & mask[2])-(256<<8); 
			if(t > 0) returnval |= t;

			t = (s1[offset+2]&0xFF) + (s2 & mask[3])-256; 
			if(t > 0) returnval |= t;
			
			return returnval;
		}
}
