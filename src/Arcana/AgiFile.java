package Arcana;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

import Generic.Sprite;
import Generic.SpriteBank;

//This code is translated from mauve's C++ code.

public class AgiFile extends SpriteBank {
	BufferedImage texture;
	int width,height,texnum;
	ArrayList<Sprite> sprites;
	public AgiFile(ByteBuffer mb, int length)
	{
		loadFile(mb,length);
		sprites = new ArrayList<Sprite>();
	}
	public AgiFile(ByteBuffer mb)
	{
		loadFile(mb,mb.limit());
		sprites = new ArrayList<Sprite>();
	}
	public void setParent(SpriteBank s)
	{
		return;
	}
	public int bits()
	{
		return 8;
	}
	public void loadFile(ByteBuffer mb,int length) {
		mb.order(ByteOrder.LITTLE_ENDIAN);
       	char[] header = new char[24];
        for(int n = 0;n < 24;n++)
        {
        	header[n]=mb.getChar();
        }
        
        width = header[12];
        height = header[13];
        
        int palsize = 256;
        switch(header[8])
        {
        	case 8: palsize = 16;break;
        	default: palsize = 256;
        }
        boolean duplicate;
        switch(header[7])
        {
        	case 20: duplicate = true;break;
        	default: duplicate = false;
        }
        //palsize = header[9]*2;
        
        //System.err.println(String.format("%s: %dx%d ...", filename, width, height));
        
        int size = width*height;
        if (size > 1024*1024) {
                System.err.println("TOO LARGE");
                return;
        }
        byte[] data;
        if(duplicate)
        {
        	data = new byte[size];
        	for(int n = 0;n < size;n+=2)
        	{
        		data[n] = mb.get();
        		data[n+1] = data[n];
        	}
        }
        else
        {
        	data = new byte[size];
        	mb.get(data);
        }
       	int[] palette = new int[256];
       	for(int n = 0;n < palsize;n++)
       	{
       		/*if(mb.remaining()<4)
       			break;*/
       		palette[n] = 	((mb.get()&0xff)<<16)|
       						((mb.get()&0xff)<<8)|
       						((mb.get()&0xff)<<0)|
       						((mb.get()&0xff)<<24);
       	}
        
     // yeah this is really stupid.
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
        if(palsize < 256)
       	{
       		for(int n = 0;n < 16;n++)
       		{
       			for(int m = 1;m < 16;m++)
           		{
           			palette[m*16+n] = palette[n];
           		}
       		}
       	}
		IndexColorModel pal = new IndexColorModel(8, 256, palette, 0, true,-1,DataBuffer.TYPE_BYTE);
		DataBuffer db = new DataBufferByte(data, width*height); 
		WritableRaster raster = Raster.createWritableRaster(pal.createCompatibleSampleModel(width,height), db, null);
		texture = new BufferedImage(pal, raster, false, null);
	}
	public byte[] getData(int x,int y, int width,int height) {
		return (byte[]) texture.getData().getDataElements(0, 0, width, height, new byte[width*height]);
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
	public ArrayList<Sprite> getSprites()
	{
		return sprites;
	}
	public void addSprite(Sprite s)
	{
		sprites.add(s);
	}
	public BufferedImage getSprite(int x,int y, int w,int h)
	{
		return texture.getSubimage(x, y, w, h);
	}
	public ColorModel getPalette(int n)
	{
		return texture.getColorModel();
	}
}
