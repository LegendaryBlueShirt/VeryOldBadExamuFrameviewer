package Arcana3;

import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.IndexColorModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import Util.ImgUtil;

import Arcana.ArcanaBox;
import Arcana.ArcanaFrame;
import Generic.Animation;
import Generic.Character;
import Generic.Frame;

public class ToMugen {
	final static String slash = System.getProperty("file.separator");
	public static void toMugen(Character c,boolean dumpImages)throws IOException
	{
		ActFile3 everything = new ActFile3(c);
		ArrayList<IndexColorModel> palettes = PaletteFile3.getPalettes(c.getPaletteFile());
		//First, set up the options for the output def file.
		String outFolderName = c.getName()+"mugen";
		File outFolder = new File(outFolderName);
		outFolder.mkdir();
		String def = outFolderName+slash+c.getName()+".def";
		PrintStream p = new PrintStream(new FileOutputStream(new File(def)));
		p.println("[Output]");
		p.println("filename = "+c.getName()+".sff");
		p.println("[Option]");
		p.println("sprite.compress.8 = rle8");
		p.println("sprite.detectduplicates = 1");
		p.println("sprite.autocrop = 1");
		p.println("pal.reverseact = 1");
		p.println("pal.reversepng = 0");
		
		//Now we create the palettes to be included.
		int numPals = everything.getMaxPalettes();
		String palFolderName = outFolderName+slash+"palettes";
		File palFolder = new File(palFolderName);
		palFolder.mkdir();
		p.println("[Pal]");
		int palNum = 0;
		for(IndexColorModel i:palettes)
		{
			String actFileName = (palNum++)+".act";
			FileOutputStream palOut = new FileOutputStream(palFolderName+slash+actFileName);
			for(int n = 0;n < 256;n++)
			{
				palOut.write(i.getRed(n));
				palOut.write(i.getGreen(n));
				palOut.write(i.getBlue(n));
			}
			palOut.close();
			String line;
			if(palNum <= numPals)
			{
				line = String.format("1,%d, %s, 0,255", palNum,"palettes"+slash+actFileName);
			}
			else
			{
				line = String.format("2,%d, %s, 0,255", palNum-numPals,"palettes"+slash+actFileName);
			}
			p.println(line);
		}
		
		ArrayList<Animation> animations = everything.getAnimations();
		StringBuffer[] animInfo = new StringBuffer[8];
		StringBuffer[] sprInfo = new StringBuffer[2];
		for(int n = 0;n < 8;n++)
		{
			animInfo[n] = new StringBuffer();
		}
		sprInfo[0] = new StringBuffer();
		sprInfo[1] = new StringBuffer();
		sprInfo[0].append("[Option]\nsprite.usepal = 1,1\n[Sprite]\n");
		sprInfo[1].append("[Option]\nsprite.usepal = -1\n[Sprite]\n");
		StringBuffer[] clsn = new StringBuffer[3];
		clsn[1] = new StringBuffer();
		clsn[2] = new StringBuffer();
		int[] clsncounts = new int[3];
		PrintStream airOut = new PrintStream(new FileOutputStream(new File(outFolderName+slash+c.getName()+".air")));
		for(Animation a:animations)
		{
			int subAnims = 0;
			String animFolder = "anim"+a.getIndex();
			new File(outFolderName+slash+animFolder).mkdir();
			Frame[] frames = a.getFrames();
			int frameNum = 0;
			for(Frame f:frames)
			{
				int subFramePos = 0;
				Frame current = f;
				if(f == null)
					continue;
				int duration = current.getDuration();
				if(duration <= 0)
					continue;
				while(current != null)
				{
					if(subAnims == subFramePos)
					{
						animInfo[subFramePos].append(
							String.format("[Begin Action %d]\n",a.getIndex()+subFramePos*10000));
						subAnims++;
					}
					if(subFramePos == 0)
					{
						int[] boxes = ((ArcanaFrame)current).getBoxes();
						int numboxes = ((ArcanaFrame)current).getNumBoxes();
						clsncounts[1] = 0;
						clsncounts[2] = 0;
						for(int b=0;b < numboxes;b++)
						{
							ArcanaBox box = (ArcanaBox) (everything.getBox(boxes[b]));
							int properties = box.getTypeFlag();
							int clsnNum = 1;
							switch(properties)
							{
								case 4:
								case 6: continue;
								case 1:
								case 2:
								case 3: clsnNum = 2; break;
								case 0: if(numboxes == 1) 
											clsnNum=2;
										else continue;
										break;
								default: break;
							}
							int x = (int) box.getX();
							int y = (int) box.getY();
							int width = (int) box.getWidth();
							int height = (int) box.getHeight();
							clsn[clsnNum].append(String.format("Clsn%d[%d] = %d, %d, %d, %d\n",clsnNum,clsncounts[clsnNum]++,x,y,x+width,y+height));
						}
						if(clsncounts[1] > 0)
						{
							animInfo[0].append(String.format("Clsn1: %d\n", clsncounts[1]));
							animInfo[0].append(clsn[1].toString());
							clsn[1].setLength(0);
						}
						if(clsncounts[2] > 0)
						{
							animInfo[0].append(String.format("Clsn2: %d\n", clsncounts[2]));
							animInfo[0].append(clsn[2].toString());
							clsn[2].setLength(0);
						}
					}
					int spriteGroup = a.getIndex()+subFramePos*10000;
					int image = frameNum;
					int xaxis = Integer.parseInt(current.getSpriteData().getProperty("xaxis"));
					int yaxis = Integer.parseInt(current.getSpriteData().getProperty("yaxis"));
					animInfo[subFramePos].append(String.format("%d,%d ,0,0, %d\n", spriteGroup,image,duration));
					String imageName = "sprite"+subFramePos+"_"+frameNum+".png";
					String imageFolderName = outFolderName+slash+animFolder;
					BufferedImage bi = current.getSpriteData().getSprite().getBufferedImage();
					WritableRaster wr = bi.getRaster();
					//Let's pre-rotate the image since we can't use affinetransform.
					int flag = Integer.parseInt(current.getSpriteData().getProperty("flags"));
					if((flag&28) == 4)
					{
						//rotate 90 degrees, flip vertically.
						wr = ImgUtil.flipRaster(bi.getWidth(), bi.getHeight(), wr, false, true);
						wr = ImgUtil.rotateRaster(bi.getWidth(), bi.getHeight(), wr, 270);
					}
					if((flag&28) == 8)
					{
						//flip vertically.
						wr = ImgUtil.flipRaster(bi.getWidth(), bi.getHeight(), wr, false, true);
					}
					if((flag&28) == 12)
					{
						//rotate 90 degrees.
						wr = ImgUtil.rotateRaster(bi.getWidth(), bi.getHeight(), wr, 270);
					}
					if((flag&28) == 20)
					{
						//rotate 270 degrees.
						wr = ImgUtil.rotateRaster(bi.getWidth(), bi.getHeight(), wr, 90);
					}
					if((flag&28) == 16)
					{
						//flip horizontally.
						wr = ImgUtil.flipRaster(bi.getWidth(), bi.getHeight(), wr, true, false);
					}
					if((flag&28) == 24)
					{
						//rotate 180 degrees.
						wr = ImgUtil.flipRaster(bi.getWidth(), bi.getHeight(), wr, true, true);
					}
					if((flag&28) == 28)
					{
						//rotate 90 degrees, flip horizontally.
						wr = ImgUtil.flipRaster(bi.getWidth(), bi.getHeight(), wr, true, false);
						wr = ImgUtil.rotateRaster(bi.getWidth(), bi.getHeight(), wr, 270);
					}
					bi = new BufferedImage(bi.getColorModel(), wr, false, null);
					
					ColorModel cm = bi.getColorModel();
					int spr = 1;
					if(palettes.contains(cm))
					{
						int currentPalette = palettes.indexOf(cm);
						if(currentPalette<=numPals)
						{
							spr=0;
						}
					}
					sprInfo[spr].append(String.format("%d,%d, %s, %d,%d\n",spriteGroup,image,animFolder+slash+imageName,-1*xaxis,yaxis));
					if(dumpImages)
						ImageIO.write(bi, "png", new File(imageFolderName+slash+imageName));
					subFramePos++;
					current = current.getSubFrame();
				}
				frameNum++;
			}
			//System.out.println("Completed anim "+a.getIndex());
		}
		for(StringBuffer s:animInfo)
		{
			airOut.print(s.toString());
		}
		p.print(sprInfo[0].toString());
		p.print(sprInfo[1].toString());
		airOut.close();
		p.close();
	}
	public static void main(String args[])throws IOException
	{
		System.out.println("Location of chara folder?");
		int num;
		String foldername;
		BufferedReader br = new BufferedReader(new InputStreamReader(System.in));;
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
		System.out.println("Output images? (Y/N)");
		String prompt = br.readLine().toUpperCase();
		boolean imageDump = prompt.substring(0, 1).equals("Y");
		File act = new File(foldername);
		Loader.getInstance().setFile(act);
		toMugen(Loader.Characters.values()[num],imageDump);
	}
}
