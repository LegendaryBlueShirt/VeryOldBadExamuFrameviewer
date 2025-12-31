package Arcana;

import java.awt.image.DataBuffer;
import java.awt.image.IndexColorModel;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

public class PaletteFile {
	public static ArrayList<IndexColorModel> getPalettes(ByteBuffer mb)
	{
		return getPalettes(mb,mb.limit());
	}
	public static ArrayList<IndexColorModel> getPalettes(ByteBuffer mb, int length)
	{
		ArrayList<IndexColorModel> palettes=new ArrayList<IndexColorModel>();
		int num = length/1024;
		for(int n = 0;n < num;n++)
		{
			palettes.add(getPalette(mb));
		}
		return palettes;
	}
	public static IndexColorModel getPalette(ByteBuffer mb)
	{
		mb.order(ByteOrder.LITTLE_ENDIAN);
		int palsize = 256;
		int[] palette = new int[palsize];
		for(int n = 0;n < 256;n++)
       	{
       		/*if(mb.remaining()<4)
       			break;*/
       		palette[n] = 	((mb.get()&0xff)<<16)|
       						((mb.get()&0xff)<<8)|
       						((mb.get()&0xff)<<0)|
       						((mb.get()&0xff)<<24);
       	}
		for (int i = 0; i < (palsize/32); ++i) {
            int p1 = (i*32) + 16;
            int p2 = p1 - 8;
            
            for (int j = 0; j < 8; ++j) {
                int v = palette[p1];
                palette[p1] = palette[p2];
                palette[p2] = v;
                
                p1++;
                p2++;
            }
        }

        for (int i = 0; i < palsize; ++i) {
            int v = palette[i];
            int alpha = (v>>24)&0xff;
            alpha *= 2;
            if (alpha > 0xff) {
                alpha = 0xff;
            }
            
            palette[i] = (int) ((v&0xffffff) | (alpha<<24));
        }
		return new IndexColorModel(8, 256, palette, 0, true,0,DataBuffer.TYPE_BYTE);
	}
}
