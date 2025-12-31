package DBride;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import Arcana.ActFile;
import Arcana.ArcanaBox;
import Arcana.ArcanaFrame;
import Arcana.ArcanaSpriteMetaData;
import Generic.Frame;
import Generic.Animation;
import Generic.Sprite;
import Generic.SpriteBank;
import Generic.SpriteMetaData;
import Generic.Character;

public class ActFileDB extends ActFile {

	public ActFileDB(Character c) {
		super(c);
		// TODO Auto-generated constructor stub
	}
	public void setConstants()
	{
		maxAnims = 2560;
		maxFrames = 128;
	}
	public void loadSprites(Character c)
	{
		spriteBank = new TblFileDB(c,1);
		SpriteBank partnerBank = new TblFileDB(c,2);
		SpriteBank effectBank = new TblFileDB(c,3);
		SpriteBank extraBank = new TblFileDB(c,4);
		ArrayList<Sprite> sprites = spriteBank.getSprites();
		if(partnerBank.getSprites() != null)
		{
			int nullsprite = sprites.size();
			sprites.addAll(partnerBank.getSprites());
			sprites.remove(nullsprite);
		}
		if(effectBank.getSprites() != null)
		{
			int nullsprite = sprites.size();
			sprites.addAll(effectBank.getSprites());
			sprites.remove(nullsprite);
		}
		if(extraBank.getSprites() != null)
		{
			int nullsprite = sprites.size();
			sprites.addAll(extraBank.getSprites());
			sprites.remove(nullsprite);
		}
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
			//1 ushort sprite number
			int index = mb.getChar();
			//2 shorts axis
			int x = mb.getShort();
			int y = mb.getShort();
			int mult = mb.getInt();
			//NEW 24 Extra Bytes, unknown purpose.  Likely contains data for replication.
			byte[] misc = new byte[24];
			mb.get(misc);
			//2 floats sprite scale value
			double xscale = mb.getFloat();
			double yscale = mb.getFloat();
			n.setProperty("misc", String.format("%#050X", new BigInteger(misc)));
			n.setProperty("xaxis",String.valueOf(x));
			n.setProperty("yaxis",String.valueOf(y));
			n.setProperty("flags",String.valueOf(flags));
			n.setProperty("multiplier",String.valueOf(mult));
			n.setProperty("xscale", String.valueOf(xscale));
			n.setProperty("yscale", String.valueOf(yscale));
			n.setSprite(sprites.get(index));
		}
		System.err.println(String.format("%d sprite datums processed.", metadata.size()));
	}
	public void loadFrames(ByteBuffer mb, int totalFrames)
	{
		//Each frame is defined with 80 bytes.
		for(int n = 0;n < totalFrames;n++)
		{
			//8 shorts 16 bytes - Frames and subframes.
			Frame lastFrame = null;
			ArcanaFrame firstFrame = null;
			for(int m = 0;m < 8;m++)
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
			//48 bytes - Mostly Unknown Data
			byte[] data = new byte[48];
			mb.get(data);
			if(firstFrame!=null)
			{
				firstFrame.setDebug(data);
				//Bytes 7-8 Timing
				firstFrame.setDuration((data[7]<<8)|data[6]);
				//Byte 13 Grab Damage
				//firstFrame.setDamage((data[12]&0xff) * 100);
				//Byte 17-18 Velocity Flag
				//firstFrame.setVelFlag(Util.Math.getShort(16, data));
				//Byte 19-20 X Velocity
				//firstFrame.setXvel(Util.Math.getShort(18, data));
				//Byte 21-22 X Accel
				//firstFrame.setXacc(Util.Math.getShort(20, data));
				//Byte 23-24 Y Velocity
				//firstFrame.setYvel(Util.Math.getShort(22, data));
				//Byte 25-26 Y Accel
				//firstFrame.setYacc(Util.Math.getShort(24, data));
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
		ActFileDB everything = new ActFileDB(Loader.Characters.KUON);
		String actnumber = new File(filename).getName();
		actnumber = actnumber.substring(0,6);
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
						actnumber,System.getProperty("file.separator"),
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
class Arcana3Frame extends ArcanaFrame
{
	public Arcana3Frame(ActFile parent) {
		super(parent);
	}

	public void drawInfo(Graphics2D g,int x, int y)
	{
		//g.setColor(Color.green);
		//g.drawString(
		//		String.format("%s, %s",getSpriteData().getProperty("xaxis"),getSpriteData().getProperty("yaxis")),
		//		x, y+20);
		byte[] data = getDebug();
		if(data[12] != 0)
		{
			g.setColor(Color.red);
			g.drawString(String.format("%d Damage",data[12]*100), 5, 160);
		}
		g.setColor(Color.black);
		if((data[1]&32) == 32)
		{
			g.drawString("Air Unblockable", 5, 171);
		}
		if((data[1]&16) == 16)
		{
			g.drawString("Low Attack", 5, 182);
		}
		if((data[1]&8) == 8)
		{
			g.drawString("Overhead Attack", 5, 193);
		}
		if((data[3]&64) == 64)
		{
			g.drawString("Grab", 5, 204);
		}
		for(int n = 0;n < numboxes;n++)
		{
			Rectangle box = parent.getBox(boxes[n]);
			byte[] misc = ((ArcanaBox)box).getMisc();
			int flag = ((ArcanaBox)box).getTypeFlag();
			
			if(flag > 8 || misc[1]!=0 || misc[2]!=0 || misc[3]!=0)
			{
				g.drawString(String.format("%02d - %02d %02d %02d",flag,misc[1],misc[2],misc[3]),(int)(box.getX())+x-10,(int)(box.getY())+y);
			}
			if(misc[0] != 0)
			{
				g.setColor(new Color(255,0,0,128));
				g.drawString(String.format("%d Damage",misc[0]*100), 5, 160);
			}
		}
	}
}