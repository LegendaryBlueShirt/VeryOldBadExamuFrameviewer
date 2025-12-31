package Arcana3;

import java.awt.image.IndexColorModel;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import Util.ImgUtil;

public class PaletteFile3 {
	public static ArrayList<IndexColorModel> getPalettes(ByteBuffer mb)
	{
		if(mb!=null)
			return getPalettes(mb,mb.limit());
		else
			return new ArrayList<IndexColorModel>();
	}
	public static ArrayList<IndexColorModel> getPalettes(ByteBuffer mb, int length)
	{
		ArrayList<IndexColorModel> palettes=new ArrayList<IndexColorModel>();
		int num = mb.limit()/512;
		for(int n = 0;n < num;n++)
		{
			palettes.add(getPalette(mb));
		}
		return palettes;
	}
	public static IndexColorModel getPalette(ByteBuffer mb)
	{
		byte[] paldata = new byte[256*4];
		int r,g,b,a;
		for(int n = 0;n < 256;n++)
		{
			int value = mb.getChar();
			b = value & ImgUtil.mask555[2];
			g = (value & ImgUtil.mask555[1]) >> 5;
			r = (value & ImgUtil.mask555[0]) >> 10;
			a = (value & 0x8000) >> 15;
			paldata[n*4] = (byte) (r << 3 | r >> 2);
			paldata[n*4+1] = (byte) (g << 3 | g >> 2);
			paldata[n*4+2] = (byte) (b << 3 | b >> 2);
			paldata[n*4+3] = (byte) (a*255);
		}
		return new IndexColorModel(8,256,paldata,0,true,0);
	}
}
