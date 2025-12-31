package Arcana;

import java.awt.image.BufferedImage;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

import Generic.Sprite;
import Generic.SpriteBank;

import Generic.Character;

public class TblFile extends SpriteBank {
	protected ArrayList<Sprite> sprites;
	AgiFile[] textures;
	protected ArrayList<IndexColorModel> palettes;
	protected int highestpal = -1;
	protected String filename;
	int selectedPalette=0;
	public TblFile()
	{
		
	}
	public TblFile(Character c,boolean extra)
	{	
		filename = c.getName();
		ByteBuffer table;
		if(!extra)
		{
			table = c.getSpriteTable();
		}
		else
		{
			table = c.getSpriteTable2();
		}
		loadSpritesAndPalettes(c,extra);
		parseTbl(table);
	}
	public void loadSpritesAndPalettes(Character c,boolean extra)
	{
		palettes = PaletteFile.getPalettes(c.getPaletteFile());
		textures = ArxFile.unArx(c.getSpriteFile());
		for(AgiFile n:textures)
		{
			n.setParent(this);
		}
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
		byte[] skip = new byte[12];
		boolean stop = false;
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
			sprites.add(new Ahsprite(readOffset,texture,texx,texy,sizex,sizey,palette,
						String.format("%s_%04d",filename,index++),textures[texture]));
		}
		System.err.println(String.format("%d lines read.  Last offset was %d",index,lastOffset));
	}
	public void setPalette(int index)
	{
		if(index >= 0)
			selectedPalette = index;
		else
			selectedPalette = 0;
	}
	public int getMaxPalettes()
	{
		return highestpal;
	}
	public IndexColorModel getPalette(int index)
	{
		/*if((index <= highestpal) && (highestpal > -1))
			return palettes.get(selectedPalette);
		else*/
		if(palettes.size()> index)
			return palettes.get(index);
		return palettes.get(selectedPalette);
	}
	public ArrayList<Sprite> getSprites()
	{
		return sprites;
	}
	
}

class Ahsprite extends Sprite {
	long offset;
	int texture,texx,texy,palette;
	AgiFile parent;
	Ahsprite(long offset,int texture,int texx,int texy,int width,int height,int palette,String name,AgiFile parent)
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
	
	public boolean is16bit()
	{
		return false;
	}
	
	public BufferedImage getBufferedImage() {
		if(raster == null) {
			DataBuffer db = new DataBufferByte(parent.getData(texx,texy,width,height), width*height);
			colorModel = (IndexColorModel) parent.getPalette(palette);
			raster = Raster.createWritableRaster(colorModel.createCompatibleSampleModel(width,height), db, null);
		}
		return new BufferedImage(colorModel, raster, false, null);
	}
}
