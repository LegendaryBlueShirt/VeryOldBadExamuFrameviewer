package Arcana2;

import java.awt.Transparency;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.ComponentColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.PixelInterleavedSampleModel;
import java.awt.image.Raster;
import java.awt.image.SampleModel;
import java.awt.image.WritableRaster;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

import javax.imageio.ImageIO;

import Decompress.Unpk3;
import Util.FileTools;
import Util.ImgUtil;

public class StageLoaderAH2 {
	final static ColorModel rgbmodel2 = new ComponentColorModel(ColorSpace.getInstance(ColorSpace.CS_sRGB)	, true, false, Transparency.TRANSLUCENT, DataBuffer.TYPE_BYTE); 
	public static void main(String[] args)throws IOException
	{
		String filename;
		if(args.length > 0)
		{
			filename = args[0];
		}
		else
		{
			BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
			filename = br.readLine();
		}
		File f = new File(filename);
		
		if(f.exists())
			if(f.isDirectory())
				for(File subfolder:f.listFiles())
				{
					if(subfolder.isDirectory())
						{
								String name = subfolder.getName();
								//name = name+".png";
								loadPk3(subfolder.getPath(),name);
						}
				}
	}
	
	public static byte[] conv16(byte[] data)
	{
		byte[] imgdata = new byte[data.length*2];
		int r,g,b;
		for(int n = 0;n < imgdata.length/4;n++)
		{
			int value = (data[n*2]&0xff) | ((data[n*2+1]&0xff) << 8);
			b = value & ImgUtil.mask565[2];
			g = (value & ImgUtil.mask565[1]) >> 5;
			r = (value & ImgUtil.mask565[0]) >> 11;
			imgdata[n*4] = (byte) (r << 3 | r >> 2);
			imgdata[n*4+1] = (byte) (g << 2 | g >> 4);
			imgdata[n*4+2] = (byte) (b << 3 | b >> 2);
			imgdata[n*4+3] = (byte)0xFF;
		}
		return imgdata;
	}
	
	public static void loadPk3(String filename,String outname)
	{
		File folder = new File(filename);
		int bpp = 4;
		int tilesize = 512;
		int tx = 3;
		int ty = 4;
		int width = tilesize*tx;
		int height = tilesize*ty;
		byte[] rasterdata = new byte[width*height*bpp];
		int row = 0;
		int column = 0;
		System.out.println(outname);
		char suffix = 'a';
		for(File f:folder.listFiles())
		{
			System.out.println(f.getName());
			byte[] buffer = conv16(Unpk3.decompress(FileTools.openFile(f.getAbsolutePath())));
			for(int x = 0;x < 4;x++)
			{
				System.out.println(row+", "+column);
				int startpos = row * tilesize * (bpp*width) + column*tilesize*bpp;
				for(int y = 0;y < tilesize;y++)
				{
					System.arraycopy(buffer, x*1048576+y*tilesize*bpp, rasterdata, startpos+y*width*bpp, tilesize*bpp);
				}
				column++;
				if(column>=tx)
				{
					column = 0;
					row++;
				}
				if(row >= ty)
				{
					row = 0;
					System.out.println("Saving");
					try {
						saveImage(rasterdata,width,height,outname+"_"+suffix+".png");
						suffix++;
					} catch (IOException e) {
						// TODO Auto-generated catch block
						e.printStackTrace();
					}
				}
			}
		}
	}
	
	public static void saveImage(byte[] rasterdata, int width, int height, String name) throws IOException
	{
		SampleModel sm = new PixelInterleavedSampleModel(DataBuffer.TYPE_BYTE,
                width,
                height,
                4,
                width*4,
                new int[]{0,1,2,3});
		DataBufferByte db = new DataBufferByte(rasterdata, rasterdata.length);
		WritableRaster raster = Raster.createWritableRaster(sm, db, null);
		BufferedImage stage = new BufferedImage(rgbmodel2, raster, false, null);
		ImageIO.write(stage, "png", new File(name));
	}
	
	public static int getInt(byte[] buffer, int offset)
	{
		return (buffer[offset]&0xff) | ((buffer[offset+1]&0xff) << 8) | ((buffer[offset+2]&0xff) << 16) | ((buffer[offset+3]&0xff) << 24);
	}
}
