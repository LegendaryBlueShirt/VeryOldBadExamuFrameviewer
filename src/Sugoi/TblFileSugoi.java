package Sugoi;

import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.Raster;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import Arcana.AgiFile;
import Arcana.ArxFile;
import Arcana.PaletteFile;
import Arcana.TblFile;
import Arcana2.Loader;
import Generic.Character;
import Generic.Sprite;

public class TblFileSugoi extends TblFile {
	byte[] data;
	AgiFile[] textures;
	AgiFile[] effect;
	TblFileSugoi(Character c,boolean extra)
	{
		super(c,extra);
	}
	public void parseTbl(ByteBuffer mb)
	{
		mb.order(ByteOrder.LITTLE_ENDIAN);
		sprites = new ArrayList<Sprite>();
		//Insert blank sprite to start list at 1
		sprites.add(null);
		long readOffset;
		long lastOffset = 0;
		int index = 0;
		highestpal = 1;
		byte[] skip = new byte[12];
		while(true)
		{
			readOffset = mb.getInt();
			if(readOffset == -1)
			{
				break;
			}
			if(readOffset == 0 && lastOffset != 0)
			{
				mb.get(skip);
				index++;
				sprites.add(null);
				continue;
			}
			else
			{
				lastOffset = readOffset;
			}
			if(readOffset < 0)
				readOffset+=0xffffffff;
			int texture=mb.getChar(),texx=mb.getChar(),texy=mb.getChar(),
			sizex=mb.getChar(),sizey=mb.getChar(),palette=mb.getChar();
			if(texture < textures.length)
				sprites.add(new Ah2sprite((int)readOffset,texture,texx,texy,sizex,sizey,palette,
						String.format("%s_%04d",filename,index++),textures[texture]));
			else
				sprites.add(new Ah2sprite((int)readOffset,texture-textures.length,texx,texy,sizex,sizey,palette,
						String.format("%s_%04d",filename,index++),effect[texture-textures.length]));
		}
		System.err.println(String.format("%d lines read.  Last offset was %d",index,lastOffset));
	}
	public void loadSpritesAndPalettes(Character c,boolean extra)
	{
		palettes = PaletteFile.getPalettes(c.getPaletteFile());
		textures = ArxFile.unArx(c.getSpriteFile());
		for(AgiFile n:textures)
		{
			n.setParent(this);
		}
		effect = ArxFile.unArx(c.getSpriteFile2());
		for(AgiFile n:effect)
		{
			n.setParent(this);
		}
	}
	public byte[] getData(long offset, int size)
	{
		byte[] returnbytes = new byte[size];
		System.arraycopy(data, (int)offset, returnbytes, 0, size);
		return returnbytes;
	}

	public static void main(String[] args)throws IOException
	{
		TblFileSugoi images = new TblFileSugoi(Loader.Characters.HEART,false);
		ArrayList<Sprite> sprites = images.getSprites();
		String output = String.format("output%s",System.getProperty("file.separator"));
		File outputdir = new File(output);
		if(!outputdir.exists())
			outputdir.mkdir();
		for(Sprite n:sprites)
		{
			if(n == null)
				continue;
			String imagename = String.format("%s%s.png", output,n.getName());
			System.err.println(String.format("Now saving %s",imagename));
			ImageIO.write(n.getBufferedImage(), "png", new File(imagename));
		}
	}
}

class Ah2sprite extends Sprite {
	long offset;
	int texture,texx,texy,palette;
	AgiFile parent;
	Ah2sprite(long offset,int texture,int texx,int texy,int width,int height,int palette,String name,AgiFile parent)
	{
		this.offset=offset;
		this.texture=texture;
		this.texx=texx;
		this.texy=texy;
		this.width=width;
		this.height=height;
		this.palette=palette;
		this.setName(name);
		this.parent=parent;
	}
	/*public Image getImage()
	{
		if(img != null)
			return img;

		byte[] data = parent.getData(texx,texy,width,height);
		img =  Toolkit.getDefaultToolkit().createImage(new MemoryImageSource(width, height, parent.getPalette(palette), data, 0, width));
		return img;
	}*/
	public boolean is16bit()
	{
		return false;
	}
	public BufferedImage getBufferedImage() {
		if(raster == null) {
			DataBuffer db = new DataBufferByte(parent.getData(texx,texy,width,height), width*height);
			colorModel = parent.getPalette(palette);
			raster = Raster.createWritableRaster(colorModel.createCompatibleSampleModel(width,height), db, null);
		}
		return new BufferedImage(colorModel, raster, false, null);
	}
}