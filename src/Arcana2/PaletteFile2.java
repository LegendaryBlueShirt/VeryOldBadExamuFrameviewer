package Arcana2;

import java.awt.image.IndexColorModel;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import Util.ImgUtil;

public class PaletteFile2 {
	public static ArrayList<IndexColorModel> getPalettes(ByteBuffer mb)
	{
		return getPalettes(mb,mb.limit());
	}
	public static ArrayList<IndexColorModel> getPalettes(ByteBuffer mb, int length)
	{
		ArrayList<IndexColorModel> palettes=new ArrayList<IndexColorModel>();
		int num = length/512;
		for(int n = 0;n < num;n++)
		{
			palettes.add(getPalette(mb));
		}
		return palettes;
	}
	public static IndexColorModel getPalette(ByteBuffer mb)
	{
		byte[] paldata = new byte[256*4];
		int r,g,b;
		for(int n = 0;n < 256;n++)
		{
			int value = mb.getChar();
			b = value & ImgUtil.mask565[2];
			g = (value & ImgUtil.mask565[1]) >> 5;
			r = (value & ImgUtil.mask565[0]) >> 11;
			paldata[n*4] = (byte) (r << 3 | r >> 2);
			paldata[n*4+1] = (byte) (g << 2 | g >> 4);
			paldata[n*4+2] = (byte) (b << 3 | b >> 2);
			paldata[n*4+3] = (byte)0xFF;
		}
		return new IndexColorModel(8,256,paldata,0,true,0);
	}
}
