package DBride;

import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.DataBufferInt;
import java.awt.image.DirectColorModel;
import java.awt.image.Raster;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;

import javax.imageio.ImageIO;

import Util.ImgUtil;

import Generic.Character;
import Arcana.TblFile;
import Decompress.UnDDS;
import Generic.Sprite;
import Generic.SpriteBank;

import Arcana3.PaletteFile3;
import Arcana3.DDSFile;

public class TblFileDB extends TblFile {
	HashMap<Integer,DDSFile> DDSfiles;
	byte[] data;
	TblFileDB(Character c, boolean extra)
	{
		super(c,extra);
	}

	TblFileDB(Character c, int pack)
	{
		filename = c.getName();
		ByteBuffer table = null;
		switch(pack)
		{
		case 1: table = c.getSpriteTable();break;
		case 2: table = c.getSpriteTable2();break;
		case 3: table = c.getSpriteTable3();break;
		case 4: table = c.getSpriteTable4();break;
		}
		loadSpritesAndPalettes(c,pack);
		parseTbl(table);
	}

	public void parseTbl(ByteBuffer mb)
	{
		if(mb == null)
			return;
		//loadData();
		if(sprites == null)
		{
			sprites = new ArrayList<Sprite>();
			//Insert blank sprite to start list at 1
			sprites.add(null);
		}
		if(mb.remaining() < 4){
			return;}
		long readOffset;
		long lastOffset = 0;
		int index = 0;
		byte[] skip = new byte[12];
		boolean stop=false;
		DDSFile dds;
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
			int texture=mb.getChar(),texx=mb.getChar(),texy=mb.getChar(),
			sizex=mb.getChar(),sizey=mb.getChar(),palette=mb.getChar();
			if(!stop && palette > highestpal)
				highestpal = palette;
			else
				stop = true;
			if(readOffset != -2)
				lastOffset = readOffset;
			else
			{
				if(DDSfiles == null)
				{
					DDSfiles = new HashMap<Integer,DDSFile>();
				}
				if(!DDSfiles.containsKey(texture))
				{
					dds = new DDSFile();
					DDSfiles.put(texture, dds);
				}
				else
				{
					dds = DDSfiles.get(texture);
				}
				sprites.add(new Ah3sprite(readOffset,texture,texx,texy,sizex,sizey,palette,
						String.format("%s_%04d",filename,index++),dds));
				continue;
			}
			readOffset&=0xffffffff;
			switch(palette)
			{
			case 0xfffe:
				dds = DDSfiles.get(texture);
				dds.setTexnum(texture);
				dds.setHeight(sizey);
				dds.setWidth(sizex);
				//ByteBuffer ddsData = ByteBuffer.wrap(data,(int)readOffset,(sizex*sizey/2)+128);
				//ddsData.position((int) readOffset);
				//ddsData.order(ByteOrder.LITTLE_ENDIAN);
				try{
					dds.setData(UnDDS.decompress(data,(int)readOffset));
				}
				catch(Exception e)
				{
					e.printStackTrace();
					System.exit(0);
				}
				index++;
				break;
			default:
				sprites.add(new Ah3sprite(readOffset,texture,texx,texy,sizex,sizey,palette,
						String.format("%s_%04d",filename,index++),this));
			}
		}
		System.err.println(String.format("%d lines read.",index));
	}
	public void loadSpritesAndPalettes(Character c,int pack)
	{
		switch(pack)
		{
		case 1:
			palettes = PaletteFile3.getPalettes(c.getPaletteFile());
			data = c.getSpriteFile().array();
			break;
		case 2:
			palettes = PaletteFile3.getPalettes(c.getPaletteFile2());
			data = c.getSpriteFile2().array();
			break;
		case 3:
			palettes = PaletteFile3.getPalettes(c.getPaletteFile3());
			data = c.getSpriteFile3().array();
			break;
		case 4:
			palettes = PaletteFile3.getPalettes(c.getPaletteFile4());
			if(c.getSpriteFile4() == null)
				return;
			data = c.getSpriteFile4().array();
			break;
		}
	}
	public byte[] getData(long offset, int size)
	{
		byte[] returnbytes = new byte[size];
		System.arraycopy(data, (int)offset, returnbytes, 0, size);
		return returnbytes;
	}

	/*public static void main(String[] args)throws IOException
	{
		TblFile3 images = new TblFile3(Loader.Characters.HEART,false);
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
			BufferedImage bi = n.getBufferedImage();
			if(bi!=null)
				ImageIO.write(bi, "png", new File(imagename));
		}
	}*/
	public static void main(String args[])throws IOException
	{
		System.out.println("Location of chara folder?");
		int num;
		String foldername;
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
		if(args.length > 0)
		{
			foldername = args[0];
		}
		else
		{
			foldername = br.readLine();
		}
		System.out.println("Input character number.");
		num = Integer.parseInt(br.readLine());
		File act = new File(foldername);
		Loader.getInstance().setFile(act);
		imageDump(Loader.Characters.values()[num]);
	}
	static void imageDump(Character c)
	{
		File dest = new File("dump");
		dest.mkdir();
		String subfoldername = "dump/"+c.getName();
		File subfolder = new File(subfoldername);
		subfolder.mkdir();

		File effectfolder = new File("dump/"+c.getName()+"/effect");
		effectfolder.mkdir();
		File partnerfolder = new File("dump/"+c.getName()+"/partner");
		partnerfolder.mkdir();
		File extrafolder = new File("dump/"+c.getName()+"/extra");
		extrafolder.mkdir();

		SpriteBank spriteBank = new TblFileDB(c,1);
		SpriteBank partnerBank = new TblFileDB(c,2);
		SpriteBank effectBank = new TblFileDB(c,3);
		SpriteBank extraBank = new TblFileDB(c,4);
		ArrayList<Sprite> sprites = spriteBank.getSprites();

		if(sprites!=null)
			for(Sprite n:sprites)
			{
				if(n==null)
					continue;
				try {
					BufferedImage bi = n.getBufferedImage();
					if(bi!=null)
						ImageIO.write(bi, "png", new File(String.format("%s/%s.png", subfoldername,n.getName())));
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					break;
				}
			}
		sprites = effectBank.getSprites();
		if(sprites!=null)
			for(Sprite n:sprites)
			{
				if(n==null)
					continue;
				try {
					BufferedImage bi = n.getBufferedImage();
					if(bi!=null)
						ImageIO.write(bi, "png", new File(String.format("%s/effect/%s.png", subfoldername,n.getName())));
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					System.exit(0);
				}
			}
		sprites = partnerBank.getSprites();
		if(sprites!=null)
			for(Sprite n:sprites)
			{
				if(n==null)
					continue;
				try {
					BufferedImage bi = n.getBufferedImage();
					if(bi!=null)
						ImageIO.write(bi, "png", new File(String.format("%s/partner/%s.png", subfoldername,n.getName())));
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					System.exit(0);
				}
			}
		sprites = extraBank.getSprites();
		if(sprites!=null)
			for(Sprite n:sprites)
			{
				if(n==null)
					continue;
				try {
					BufferedImage bi = n.getBufferedImage();
					if(bi!=null)
						ImageIO.write(bi, "png", new File(String.format("%s/extra/%s.png", subfoldername,n.getName())));
				} catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
					System.exit(0);
				}
			}
	}
}

class Ah3sprite extends Sprite {
	long offset;
	int texture,texx,texy,palette;
	SpriteBank parent;
	final static ColorModel bgrmodel = new DirectColorModel(ColorSpace.getInstance(ColorSpace.CS_sRGB),32,0xff,0xff00,0xff0000,0xff000000,false,DataBuffer.TYPE_INT);
	Ah3sprite(long offset,int texture,int texx,int texy,int width,int height,int palette,String name,SpriteBank parent)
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

		if(palette == 0xbfff){
			ByteBuffer data = ByteBuffer.wrap(parent.getData(offset, width*height*2));
			data.order(ByteOrder.LITTLE_ENDIAN);
			int[] pixels = new int[width*height];
			for(int n = 0;n < pixels.length;n++)
			{
				pixels[n] = ImgUtil.pix4444toARGB(data.getChar());
			}
			img =  Toolkit.getDefaultToolkit().createImage(new MemoryImageSource(width, height, ColorModel.getRGBdefault(), pixels, 0, width));
		}
		else if(palette == 0x7fff)
		{
			ByteBuffer data = ByteBuffer.wrap(parent.getData(offset, width*height*2));
			data.order(ByteOrder.LITTLE_ENDIAN);
			int[] pixels = new int[width*height];
			for(int n = 0;n < pixels.length;n++)
			{
				pixels[n] = ImgUtil.pix555toARGB(data.getChar());
			}
			img =  Toolkit.getDefaultToolkit().createImage(new MemoryImageSource(width, height, ColorModel.getRGBdefault(), pixels, 0, width));
		}
		else if(palette == 0xffff)
		{
			//int[] pixels = ((DDSFile)parent).getSprite(texx,texy, width,height);
			//img =  Toolkit.getDefaultToolkit().createImage(new MemoryImageSource(width, height, bgrmodel, pixels, 0, width));
			return ((DDSFile)parent).getSprite(texx,texy, width,height);
		}
		else{
			byte[] data = parent.getData(offset, width*height);
			img =  Toolkit.getDefaultToolkit().createImage(new MemoryImageSource(width, height, parent.getPalette(palette), data, 0, width));
		}
		return img;
	}*/
	public boolean is16bit()
	{
		return palette == 0xbfff;
	}
	public BufferedImage getBufferedImage() {
		if(width == 0 || height == 0)
		{
			return null;
		}
		if(raster == null) {
			DataBuffer db = null;
			if(palette == 0xbfff){
				colorModel = ColorModel.getRGBdefault();
				byte[] buf = parent.getData(offset, width*height*2);
				db = new DataBufferInt(width*height);
				for (int i = 0; i < buf.length; i+=2) {
					int pix = (buf[i]&0xff) | (buf[i+1]&0xff) << 8;
					db.setElem(i/2, ImgUtil.pix4444toARGB(pix));
				}
			}
			else if(palette == 0x7fff)
			{
				colorModel = ColorModel.getRGBdefault();
				byte[] buf = parent.getData(offset, width*height*2);
				db = new DataBufferInt(width*height);
				for (int i = 0; i < buf.length; i+=2) {
					int pix = (buf[i]&0xff) | (buf[i+1]&0xff) << 8;
					db.setElem(i/2, ImgUtil.pix555toARGB(pix));
				}
			}
			else if(palette == 0xffff)
			{
				//cm = bgrmodel;
				//int[] data = ((DDSFile)parent).getSprite(texx,texy, width,height);
				//db = new DataBufferInt(data, data.length);
				return ((DDSFile)parent).getSprite(texx,texy, width,height);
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
