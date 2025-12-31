package Arcana3;

import java.awt.Transparency;
import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.ComponentColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.awt.image.DirectColorModel;
import java.awt.image.PixelInterleavedSampleModel;
import java.awt.image.Raster;
import java.awt.image.SampleModel;
import java.awt.image.WritableRaster;
import java.util.ArrayList;

import Decompress.UnDDS;
import Generic.Sprite;
import Generic.SpriteBank;

public class DDSFile extends SpriteBank{
	final ColorModel rgbmodel1 = new DirectColorModel(ColorSpace.getInstance(ColorSpace.CS_sRGB),32,0xff,0xff00,0xff0000,0xff000000,false,DataBuffer.TYPE_INT);
	final ColorModel rgbmodel2 = new ComponentColorModel(ColorSpace.getInstance(ColorSpace.CS_sRGB)	, true, false, Transparency.TRANSLUCENT, DataBuffer.TYPE_BYTE); 
	//int[] data;
	byte[] data;
	BufferedImage texture;
	int texnum,width,height;
	ArrayList<Sprite> sprites;
	public void setData(byte[] rasterData) {
		SampleModel sm = new PixelInterleavedSampleModel(DataBuffer.TYPE_BYTE,
                width,
                height,
                4,
                width*4,
                new int[]{0,1,2,3});
		DataBufferByte db = new DataBufferByte(rasterData, rasterData.length);
		WritableRaster raster = Raster.createWritableRaster(sm, db, null);
		texture = new BufferedImage(rgbmodel2, raster, false, null);
	}
	public void setData(byte[] rasterData, int offset) {
		data = new byte[524416];
		System.arraycopy(rasterData, offset, data, 0, 524416);
	}
	public void setData(int[] rasterData) {
		DataBufferInt db = new DataBufferInt(rasterData, rasterData.length);
		WritableRaster raster = Raster.createWritableRaster(rgbmodel1.createCompatibleSampleModel(width,height), db, null);
		texture = new BufferedImage(rgbmodel1, raster, false, null);
	}
	public int[] getData() {
		return texture.getData().getPixels(0, 0, width, height, new int[width*height]);
	}
	public int getWidth() {
		return width;
	}
	public void setWidth(int width) {
		this.width = width;
	}
	public int getHeight() {
		return height;
	}
	public void setHeight(int height) {
		this.height = height;
	}
	public int getTexnum() {
		return texnum;
	}
	public void setTexnum(int texnum) {
		this.texnum = texnum;
	}
	public DDSFile()
	{
		sprites = new ArrayList<Sprite>();
	}
	public ArrayList<Sprite> getSprites()
	{
		return sprites;
	}
	public void addSprite(Sprite s)
	{
		sprites.add(s);
	}
	/*public int[] getSprite(int x, int y, int w, int h)
	{
		int[] returnint = new int[w*h];
		for(int n = 0;n < h;n++)
		{
			System.arraycopy(data, (y+n)*width+x, returnint, n*w, w);
		}
		return returnint;
		return null;
	}*/
	public BufferedImage getSprite(int x,int y, int w,int h)
	{
		if(data == null)
			return texture.getSubimage(x, y, w, h);
		else
		{
			if((x%4 != 0) || (y%4 != 0) || (w%4 != 0) || (h%4 != 0))
				System.out.println("Problems!");
			//int posx = x/4;
			//int posy = y/4;
			int linewidth = w*2;
			int lineheight = h/4;
			byte[] sample = new byte[(w*h)/2];
			int start = 128+(y*width)/2 + x*2;
			try{
			for(int n = 0;n < lineheight;n++)
				System.arraycopy(data, start+n*width*2,sample,n*linewidth,linewidth);
			}catch (Exception e) {
				e.printStackTrace();
				System.out.println(w+", "+h+"    "+x+", "+y);
				System.exit(0);
			}
			try {
				sample = UnDDS.decompress(sample, 0, w, h);
			} catch (Exception e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
				System.exit(0);
			}
			SampleModel sm = new PixelInterleavedSampleModel(DataBuffer.TYPE_BYTE,
	                w,
	                h,
	                4,
	                w*4,
	                new int[]{0,1,2,3});
			DataBufferByte db = new DataBufferByte(sample, sample.length);
			WritableRaster raster = Raster.createWritableRaster(sm, db, null);
			return new BufferedImage(rgbmodel2, raster, false, null);
		}
	}
}
