package Arcana3Console;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.nio.ByteOrder;
import java.nio.ByteBuffer;

public class HIPLoader {
	final static String imgcheck = new String(new byte[]{0x48,0x49,0x50,0x00});
	final static String palcheck =  new String(new byte[]{0x48,0x50,0x41,0x4c});
	
	static BufferedImage createBufferedImage(WritableRaster r, ColorModel m)
	{
		return new BufferedImage(m,r,false,null);
	}
	static BufferedImage createBufferedImage(BufferedImage b, ColorModel m)
	{
		return createBufferedImage(b.getRaster(),m);
	}
	
	static IndexColorModel loadPalette(ByteBuffer mb)
	{
		byte[] signature = new byte[4];
		mb.get(signature);
		String sigcheck = new String(signature);
		if(sigcheck.equals(palcheck))
		{
			int endiancheck = mb.getInt();
			if(endiancheck != 293)
			{
				mb.order(ByteOrder.LITTLE_ENDIAN);
				mb.position(4);
				endiancheck = mb.getInt();
				if(endiancheck != 293)
				{
					System.err.println("Invalid palette file.");
					return null;
				}
			}
			int filesize = mb.getInt();
			int palsize = mb.getInt();
			int unk01 = mb.getInt();
			int unk02 = mb.getInt();
			int unk03 = mb.getInt();
			int unk04 = mb.getInt();
			int[] paldata = new int[palsize];
			for(int n = 0;n < palsize;n++)
			{
				paldata[n] = mb.getInt();
			}	
			return new IndexColorModel(8, palsize, paldata, 0, true, 0, DataBuffer.TYPE_BYTE);
		}		
		return null;
	}
	static BufferedImage loadImage(ByteBuffer mb)
	{
		byte[] signature = new byte[4];
		mb.get(signature);
		String sigcheck = new String(signature);
		if(!sigcheck.equals(imgcheck))
		{
			System.err.println("Not an image.");
			return null;
		}
		int endiancheck = mb.getInt();
		if(endiancheck != 293)
		{
			mb.order(ByteOrder.LITTLE_ENDIAN);
			mb.position(4);
			endiancheck = mb.getInt();
			if(endiancheck != 293)
			{
				System.err.println("Invalid image file.");
				return null;
			}
		}
		int filesize = mb.getInt();
		int palsize = mb.getInt();
		int texx = mb.getInt();
		int texy = mb.getInt();
		int flags = mb.getInt();
		
		int imgtype = flags&0xFF;
		
		switch(imgtype)
		{
			case 1: return load256(mb,texx,texy,palsize);
			case 16: return load32(mb,texx,texy);
			default: return null;
					
		}
	}
	static ColorModel loadImgPal(ByteBuffer mb,int palsize)
	{
		mb.getInt();//Unknown value, ignorable.
		int[] paldata = new int[palsize];
		for(int n = 0;n < palsize;n++)
		{
			paldata[n] = mb.getInt();
		}	
		return new IndexColorModel(8, palsize, paldata, 0, true, 0, DataBuffer.TYPE_BYTE);
	}
	static BufferedImage load256(ByteBuffer mb,int texx,int texy,int palsize)
	{
		mb.getInt(); //Unknown value, ignorable.
		int sizex = texx;//mb.getInt();
		int sizey = texy;//mb.getInt();
		/*int axisx = mb.getInt();
		int axisy = mb.getInt();
		mb.get(new byte[16]); //Filler*/
		//Must investigate these format differences!
		
		int[] paldata = new int[palsize];
		mb.get(new byte[palsize*4]);
		
		IndexColorModel palette = new IndexColorModel(8, palsize, paldata, 0, true, 0, DataBuffer.TYPE_BYTE); 
		byte[] imgdata = new byte[sizex*sizey];
		int position = 0;
		while(mb.hasRemaining())
		{
			byte data = mb.get();
			int count = (mb.get()&0xFF);
			for(int n = 0;n < count;n++)
			{
				imgdata[position++] = data;
			}
		}
		
		DataBuffer db = new DataBufferByte(imgdata, sizex*sizey); 
		ColorModel cm = palette;
		WritableRaster raster = Raster.createWritableRaster(cm.createCompatibleSampleModel(sizex,sizey), db, null);
		return new BufferedImage(cm,raster,false,null);
	}
	static BufferedImage load32(ByteBuffer mb,int texx,int texy)
	{
		int unk02 = mb.getInt();
		int[] imgdata = new int[texx*texy];
		int position = 0;
		while(mb.hasRemaining())
		{
			int data = mb.getInt();
			int count = (mb.get()&0xFF);
			for(int n = 0;n < count;n++)
			{
				imgdata[position++] = data;
			}
		}
		DataBuffer db = new DataBufferInt(imgdata,texx*texy);
		ColorModel cm = ColorModel.getRGBdefault();
		WritableRaster raster = Raster.createWritableRaster(cm.createCompatibleSampleModel(texx,texy), db, null);
		return new BufferedImage(cm,raster,false,null);
	}
}
