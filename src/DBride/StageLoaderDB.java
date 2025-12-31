package DBride;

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

import Decompress.UnDDS;
import Decompress.Unpk3;
import Util.FileTools;

public class StageLoaderDB {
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
		{
			if(f.isDirectory())
			{
				for(File subfile:f.listFiles())
				{
					if(subfile.getName().contains(".pk3"))
					{
						String name = subfile.getName().split("\\.")[0];
						name = name+".png";
						loadPk3(subfile.getPath(),name);
					}
				}
			}
			else
			{
				loadPk3(filename,"output.png");
			}
		}
	}
	
	public static void loadPk3(String filename,String outname)
	{
		byte[] buffer = Unpk3.decompress(FileTools.openFile(filename));
		int width = getInt(buffer,0);
		int height = getInt(buffer,4);
		int tx = width/256;
		int ty = height/256;
		int numtiles = tx*ty;
		byte[] rasterdata = new byte[width*height*4];
		try {
			for(int n = 0;n < numtiles;n++)
			{
				byte[] imgdata = UnDDS.decompress(buffer, 16+32768*n, 256, 256);
				int startx = n%tx;
				int starty = n/tx;
				int startpos = starty * 256 * (4*256*tx) + startx*256*4;
				for(int y = 0;y < 256;y++)
				{
					System.arraycopy(imgdata, y*256*4, rasterdata, startpos+y*width*4, 256*4);
				}
			}
			SampleModel sm = new PixelInterleavedSampleModel(DataBuffer.TYPE_BYTE,
	                width,
	                height,
	                4,
	                width*4,
	                new int[]{0,1,2,3});
			DataBufferByte db = new DataBufferByte(rasterdata, rasterdata.length);
			WritableRaster raster = Raster.createWritableRaster(sm, db, null);
			BufferedImage stage = new BufferedImage(rgbmodel2, raster, false, null);
			ImageIO.write(stage, "png", new File(outname));
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public static int getInt(byte[] buffer, int offset)
	{
		return (buffer[offset]&0xff) | ((buffer[offset+1]&0xff) << 8) | ((buffer[offset+2]&0xff) << 16) | ((buffer[offset+3]&0xff) << 24);
	}
}
