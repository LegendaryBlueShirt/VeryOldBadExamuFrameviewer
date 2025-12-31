package Arcana;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import Arcana.ArcanaBox;
import Generic.Frame;
import Generic.Animation;
import Generic.Sprite;
import Generic.SpriteBank;
import Generic.SpriteMetaData;

import Generic.Character;

public class ActFile {
	protected SpriteBank spriteBank;
	protected ArrayList<Frame> frames;
	protected ArrayList<ArcanaBox> boxes;
	protected ArrayList<Animation> animations;
	protected ArrayList<SpriteMetaData> metadata;
	protected int maxAnims;
	protected int maxFrames;
	public ActFile(Character c)
	{
		//Set Constants
		setConstants();
		
		//Load all sprite data
		loadSprites(c);
		
		ArrayList<Sprite> sprites = spriteBank.getSprites();
		
		//Load frame data
		ByteBuffer mb = c.getAnimationFile();
		if(mb == null)
		{
			return;
		}
		mb.order(ByteOrder.LITTLE_ENDIAN);
		mb.position(maxAnims*maxFrames*2);
		
		animations = new ArrayList<Animation>();
		for(int n = 0;n < maxAnims;n++)
		{
			int framenum = mb.get();
			if(framenum > 0)
			{
				Animation newanim = new Animation(framenum,n);
				newanim.setName(String.format("Anim %04d",n));
				animations.add(newanim);
			}
		}
		
		int totalFrames = mb.getInt();
		int totalBoxes = mb.getInt();
		int totalSprites = mb.getInt();
		frames = new ArrayList<Frame>(totalFrames+1);
		boxes = new ArrayList<ArcanaBox>(totalBoxes+1);
		//Insert a null frame to start the list at index 1.
		frames.add(null);
		boxes.add(null);
		
		//We need empty metadata objects to fill later.
		populateMetaData(totalSprites);
		
		//Load the framedata.
		loadFrames(mb,totalFrames);
		
		
		//Load the box data.
		loadBoxes(mb,totalBoxes);
		
		//Load the sprite data.
		loadSpriteMetaData(mb,sprites);
		
		//Assign frames to animations.
		for(Animation anim:animations)
		{
			if(anim == null)
			{
				continue;
			}
			mb.position(anim.getIndex()*maxFrames*2);
			for(int m = 0;m < maxFrames;m++)
			{
				int framenum = mb.getShort();
				if(framenum > 0)
				{
					anim.addFrame(frames.get(framenum));
				}
			}
		}
		
		System.err.println("Load Complete.");
	}
	public void setConstants()
	{
		maxAnims = 1344;
		maxFrames = 128;
	}
	public void loadSprites(Character c)
	{
		spriteBank = new TblFile(c,false);
	}
	public void loadSpriteMetaData(ByteBuffer mb, ArrayList<Sprite> sprites)
	{
		for(SpriteMetaData n:metadata)
		{
			if(n == null)
			{
				continue;
			}
			//Sprite format:
			//1 ushort flags
			int flags = mb.getChar();
			//2 shorts axis
			int x = mb.getShort();
			int y = mb.getShort();
			//2 byte unknown
			mb.getShort();
			//16 byte multiplier
			int mult = 0;
			for(int i = 3;i >= 0;i--)
			{
				double m = mb.getFloat();
				int value = (int) (255*m);
				mult |= (value<<(8*i));
			}
			//1 int sprite index
			int index = mb.getInt();
			n.setProperty("xaxis",String.valueOf(x));
			n.setProperty("yaxis",String.valueOf(y));
			n.setProperty("flags",String.valueOf(flags));
			n.setProperty("multiplier", String.valueOf(mult));
			if(index < sprites.size())
			{
				n.setSprite(sprites.get(index));
			}
			else
			{
				//System.out.println(index);
			}
		}
		System.err.println(String.format("%d sprite datums processed.", metadata.size()));
	}
	public void loadBoxes(ByteBuffer mb,int totalBoxes)
	{
		for(int n = 0;n < totalBoxes;n++)
		{
			//Box format:
			//1 byte signature (should be 1)
			mb.get();
			//1 byte type flag
			int type = mb.get();
			//4 bytes unused
			byte[] misc = new byte[4];
			mb.get(misc);
			//if(misc[0] != 0 || misc[1] != 0 || misc[2] != 0 || misc[3] != 0)
			//System.out.println(String.format("Box Data: %d, %d, %d, %d", misc[0],misc[1],misc[2],misc[3]));
			//2 shorts, coordinates
			int x = mb.getShort();
			int y = mb.getShort();
			//2 shorts, dimensions
			int width = mb.getShort();
			int height = mb.getShort();
			boxes.add(new ArcanaBox(x,y,width,height,type,misc));
		}
		System.err.println(String.format("%d boxes processed.", totalBoxes));
	}
	public void setPalette(int index)
	{
		spriteBank.setPalette(index);
	}
	public int getMaxPalettes()
	{
		return spriteBank.getMaxPalettes();
	}
	public void loadFrames(ByteBuffer mb, int totalFrames)
	{
		//Each frame is defined with 60 bytes.
		for(int n = 0;n < totalFrames;n++)
		{
			//4 shorts 8 bytes - Frames and subframes.
			Frame lastFrame = null;
			ArcanaFrame firstFrame = null;
			for(int m = 0;m < 4;m++)
			{
				int spriteIndex = mb.getChar();
				if(spriteIndex > 0)
				{
					if(lastFrame == null)
					{
						firstFrame = new ArcanaFrame(this);
						lastFrame = firstFrame;
						frames.add(lastFrame);
					}
					else
					{
						lastFrame.setSubFrame(new ArcanaFrame(this));
						lastFrame = lastFrame.getSubFrame();
						lastFrame.setSubFrame(true);
					}
					lastFrame.setSpriteData(metadata.get(spriteIndex));
				}
			}
			//8 shorts 16 bytes - Boxes.
			for(int m = 0;m < 8;m++)
			{
				int boxIndex = mb.getChar();
				if(boxIndex > 0){
					if(firstFrame != null)
					{
						firstFrame.addBox(boxIndex);
					}
				}
			}
			//36 bytes - Mostly Unknown Data
			byte[] data = new byte[36];
			mb.get(data);
			if(firstFrame!=null)
			{
				firstFrame.setDebug(data);
				//Byte 3 Frametype
				firstFrame.setFrameType(data[2]);
				//Bytes 7-8 Timing
				firstFrame.setDuration(((data[7]&0xff)<<8)|(data[6]&0xff));
				//Byte 9 Grab Damage
				firstFrame.setDamage((data[8]&0xff) * 100);
				//Byte 13-14 Velocity Flag
				firstFrame.setVelFlag(Util.Math.getShort(12, data));
				//Byte 15-16 X Velocity
				firstFrame.setXvel(Util.Math.getShort(14, data));
				//Byte 17-18 X Accel
				firstFrame.setXacc(Util.Math.getShort(16, data));
				//Byte 19-20 Y Velocity
				firstFrame.setYvel(Util.Math.getShort(18, data));
				//Byte 21-22 Y Accel
				firstFrame.setYacc(Util.Math.getShort(20, data));
			}
			if(firstFrame == null)
			{
				frames.add(null);
			}
		}
		System.err.println(String.format("%d frames processed.", totalFrames));
	}
	public void populateMetaData(int totalSprites)
	{
		metadata = new ArrayList<SpriteMetaData>(totalSprites+1);
		metadata.add(null);
		for(int n = 0;n < totalSprites;n++)
		{
			metadata.add(new ArcanaSpriteMetaData());
		}
	}
	public Frame getFrame(int index)
	{
		return frames.get(index);
	}
	public Rectangle getBox(int index)
	{
		return boxes.get(index);
	}
	public ArrayList<Animation> getAnimations()
	{
		return animations;
	}
	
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
		//Initialize the ISO file first.
		Loader.getInstance().setFile(new File(filename));
		//Now we can load the character.
		ActFile everything = new ActFile(Loader.Characters.HEART);
		String charname = Loader.Characters.HEART.getName();
		//We must calculate the dimensions and axis for optimum output.
		int axisx=0,axisy=0;
		int lowx=0,highx=0,lowy=0,highy=0;
		int totalWidth,totalHeight;
		for(Animation n:everything.getAnimations())
		{
			if(n == null)
			{
				continue;
			}
			for(Frame f:n.getFrames())
			{
				Frame current = f;
				while(current != null)
				{
					ArcanaSpriteMetaData smd = (ArcanaSpriteMetaData)current.getSpriteData();
					if(smd.getSprite()!=null)
					{
						int ax = smd.getXAxis();
						int ay = -1*smd.getYAxis();
						int w = smd.getSprite().getWidth();
						int h = smd.getSprite().getHeight();
						if(ax < lowx)
							lowx = ax;
						if(ay < lowy)
							lowy = ay;
						if(ax+w > highx)
							highx = ax+w;
						if(ay+h > highy)
							highy = ay+h;
					}
					current = current.getSubFrame();
				}
			}
		}
		totalWidth = highx-lowx;
		totalHeight = highy-lowy;
		axisx = -1*lowx;
		axisy = -1*lowy;
		System.err.println(String.format("Measurements: %dx%d with axis at %d,%d", totalWidth,totalHeight,axisx,axisy));
		//The actual save loop.
		for(Animation n:everything.getAnimations())
		{
			if(n == null)
			{
				continue;
			}
			int framenumber = 1;
			String animfolder = String.format("%s%s%s%s",
						charname,System.getProperty("file.separator"),
						n.getName(),System.getProperty("file.separator"));
			File outputdir = new File(animfolder);
			for(Frame f:n.getFrames())
			{
				Frame current = f;
				int subframe = 0;
				while(current != null)
				{
					ArcanaSpriteMetaData smd = (ArcanaSpriteMetaData)current.getSpriteData();
					BufferedImage bi = smd.getBufferedImage(axisx,axisy,totalWidth,totalHeight);
					if(bi != null)
					{
						if(!outputdir.exists())
						{
							outputdir.mkdirs();
							outputdir.mkdir();
						}
						String imagename = String.format("%s%03d_%d.png", animfolder,framenumber,subframe++);
						System.err.println(String.format("Now saving %s",imagename));
						ImageIO.write(bi, "png", new File(imagename));
					}
					current = current.getSubFrame();
				}
				framenumber++;
			}
		}
	}
}
