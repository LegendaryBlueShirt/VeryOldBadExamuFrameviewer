package Sugoi;

	import java.awt.image.BufferedImage;
	import java.io.File;
	import java.io.IOException;
	import java.nio.ByteBuffer;
	import java.util.ArrayList;

	import javax.imageio.ImageIO;

	import Arcana.ActFile;
	import Arcana.ArcanaFrame;
	import Arcana.ArcanaSpriteMetaData;
	import Generic.Character;
	import Generic.Frame;
	import Generic.Animation;
	import Generic.Sprite;
	import Generic.SpriteBank;
	import Generic.SpriteMetaData;

	public class ActFileSugoi extends ActFile {
		public ActFileSugoi(Character c) {
			super(c);
		}
		public void setConstants()
		{
			maxAnims = 2560;
			maxFrames = 128;
		}
		public void loadSprites(Character c)
		{
			spriteBank = new TblFileSugoi(c,false);
			if(c.hasExtra())
			{
				SpriteBank effectBank = new TblFileSugoi(c,true);
				ArrayList<Sprite> sprites = spriteBank.getSprites();
				int nullsprite = sprites.size();
				sprites.addAll(effectBank.getSprites());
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
				//4 byte multiplier
				int mult = 	(mb.get()&0xff)<<16	|
							(mb.get()&0xff)<<8	|
							(mb.get()&0xff)<<24	|
							(mb.get()&0xff)<<0	;
				n.setProperty("xaxis",String.valueOf(x));
				n.setProperty("yaxis",String.valueOf(y));
				n.setProperty("flags",String.valueOf(flags));
				n.setProperty("multiplier",String.valueOf(mult));
				n.setSprite(sprites.get(index));
			}
			System.err.println(String.format("%d sprite datums processed.", metadata.size()));
		}
		public void loadFrames(ByteBuffer mb, int totalFrames)
		{
			//Each frame is defined with 68 bytes.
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
				//36 bytes - Mostly Unknown Data
				byte[] data = new byte[36];
				mb.get(data);
				if(firstFrame!=null)
				{
					firstFrame.setDebug(data);
					//Byte 3 Frametype
					firstFrame.setFrameType(data[2]);
					//Bytes 7-8 Timing
					firstFrame.setDuration((data[7]<<2)|data[6]);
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
		
		public static void main(String[] args)throws IOException
		{
			ActFileSugoi everything = new ActFileSugoi(Loader.Characters.HEART);
			//String actnumber = new File(filename).getName();
			//actnumber = actnumber.substring(0,6);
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
							Loader.Characters.HEART.getName(),System.getProperty("file.separator"),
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
