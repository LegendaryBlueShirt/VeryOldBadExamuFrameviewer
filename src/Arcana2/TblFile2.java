package Arcana2;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.awt.image.Raster;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import Util.FileTools;
import Util.ImgUtil;

import Arcana.TblFile;
import Decompress.Unpk3;
import Generic.Sprite;
import Generic.Character;

public class TblFile2 extends TblFile {
	byte[] data;
	TblFile2(Character c,boolean extra)
	{
		super(c,extra);
	}

	public TblFile2(File f)
	{
		filename = f.getPath();
		filename = filename.substring(0, filename.length()-4);

		palettes = PaletteFile2.getPalettes(FileTools.openFile(filename+".pal"));
		data = getSpriteFile(filename).array();

		filename = f.getName();
		filename = filename.substring(0, filename.length()-4);
		parseTbl(FileTools.openFile(f));
	}

	public ByteBuffer getSpriteFile(String path) {
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		byte[] output = null;
		int n = 0;
		try{
			while(true)
			{
				String filename = String.format("%s_%02d.pk3", path,n++);
				if(!(new File(filename).exists()))
				{
					break;
				}
				baos.write(Unpk3.decompress(FileTools.openFile(filename)));
			}
			output = baos.toByteArray();
			baos.close();
		}
		catch(IOException e)
		{
			e.printStackTrace();
		}
		return ByteBuffer.wrap(output);
	}

	public void parseTbl(ByteBuffer mb)
	{
		sprites = new ArrayList<Sprite>();
		//Insert blank sprite to start list at 1
		sprites.add(null);
		long readOffset;
		long lastOffset = 0;
		int index = 0;
		boolean stop = false;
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
			if(!stop && (palette > highestpal))
				highestpal = palette;
			else
				stop=true;
			sprites.add(new Ah2sprite(readOffset,texture,texx,texy,sizex,sizey,palette,
					String.format("%s_%04d",filename,index++),this));
		}
		System.err.println(String.format("%d lines read.  Last offset was %d",index,lastOffset));
	}
	public void loadSpritesAndPalettes(Character c,boolean extra)
	{
		if(!extra)
		{
			palettes = PaletteFile2.getPalettes(c.getPaletteFile());
			data = c.getSpriteFile().array();
		}
		else
		{
			palettes = PaletteFile2.getPalettes(c.getPaletteFile2());
			data = c.getSpriteFile2().array();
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
		TblFile2 images = new TblFile2(Loader.Characters.HEART,false);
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
	TblFile2 parent;
	Ah2sprite(long offset,int texture,int texx,int texy,int width,int height,int palette,String name,TblFile2 parent)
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

	public int bits()
	{
		switch(palette)
		{
		case 0xffff: return 16;
		default: return 8;
		}
	}
	public BufferedImage getBufferedImage() {
		if(raster == null) {

			DataBuffer db = null;
			if(palette == 0xffff){
				colorModel = ColorModel.getRGBdefault();
				byte[] buf = parent.getData(offset, width*height*2);
				db = new DataBufferInt(width*height);
				for (int i = 0; i < buf.length; i+=2) {
					int pix = (buf[i]&0xff) | (buf[i+1]&0xff) << 8;
					db.setElem(i/2, ImgUtil.pix4444toARGB(pix));
				}
			}
			else
			{
				colorModel = parent.getPalette(palette);
				db = new DataBufferByte(parent.getData(offset, width*height), width*height); 
			}
			raster = Raster.createWritableRaster(colorModel.createCompatibleSampleModel(width,height), db, null);
		}
		return new BufferedImage(colorModel, raster, false, null);
	}
}
