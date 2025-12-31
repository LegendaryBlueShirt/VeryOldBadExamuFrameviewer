package Arcana;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.math.BigInteger;

import Generic.Frame;

public class ArcanaFrame extends Frame {
	protected ActFile parent;
	protected int numboxes=0;
	protected int[] boxes = new int[8];
	byte[] data;
	int[] throwBox = new int[4];
	int frametype;
	int damage=0;
	double xvel,yvel,xacc,yacc;
	int velflag;
	public ArcanaFrame(ActFile parent)
	{
		this.parent = parent;
	}
	public void addBox(int i)
	{
		boxes[numboxes++] = i;
	}
	public int[] getBoxes()
	{
		return boxes;
	}
	public int getNumBoxes()
	{
		return numboxes;
	}
	public void setFrameType(int f)
	{
		this.frametype = f;
	}
	public int getFrameType()
	{
		return frametype;
	}
	public void setDamage(int d)
	{
		damage = d;
	}
	public void setVelFlag(int i)
	{
		velflag = i;
	}
	public int getVelFlag() {
		return velflag;
	}
	public void setXvel(int i) {
		xvel = i/100.0;
	}
	public double getXvel() {
		return xvel;
	}
	public void setYvel(int i) {
		yvel = i/100.0;
	}
	public double getYvel() {
		return yvel;
	}
	public void setXacc(int i) {
		xacc = i/100.0;
	}
	public double getXacc() {
		return xacc;
	}
	public void setYacc(int i) {
		yacc = i/100.0;
	}
	public double getYacc() {
		return yacc;
	}
	
	@Override
	public void drawDebug(Graphics2D g, int x, int y)
	{
		g.setColor(Color.black);
		byte[] debug = getDebug();
		int yoff = 0;
		if(debug != null) {
			int length = debug.length*2+2;
			g.drawString(String.format("%#0"+length+"X", new BigInteger(debug)), x,y);
			yoff += 12;
		}
		String m = this.getSpriteData().getProperty("misc");
		if(m != null) {
			int window = 2;
			while(window < m.length()) {
				g.drawString(m.substring(window, window+4), x+window*12,y+yoff);
				window+=4;
			}
		}
		Frame subFrame = this.getSubFrame();
		if(subFrame != null) {
			subFrame.drawDebug(g, x+5, y+yoff+12);
		}
	}
	public BufferedImage getIdealCanvas(boolean[] flags)
	{
		int lowx=0,lowy=0,highx=0,highy=0;
		Frame f = this;
		while(f != null)
		{
			int ax = ((ArcanaSpriteMetaData)f.getSpriteData()).getXAxis();
			int ay = -1*((ArcanaSpriteMetaData)f.getSpriteData()).getYAxis();
			int w = f.getSpriteData().getSprite().getWidth();
			int h = f.getSpriteData().getSprite().getHeight();
			if(ax < lowx)
				lowx = ax;
			if(ay < lowy)
				lowy = ay;
			if(ax+w > highx)
				highx = ax+w;
			if(ay+h > highy)
				highy = ay+h;
			f = f.getSubFrame();
		}
		for(int n = 0;n < numboxes;n++)
		{
			Rectangle box = parent.getBox(boxes[n]);
			int ax = (int) box.getX();
			int ay = (int) box.getY();
			int w = (int) box.getWidth();
			int h = (int) box.getHeight();
			if(ax < lowx)
				lowx = ax;
			if(ay < lowy)
				lowy = ay;
			if(ax+w > highx)
				highx = ax+w;
			if(ay+h > highy)
				highy = ay+h;
		}
		int totalWidth = highx-lowx;
		int totalHeight = highy-lowy;
		int axisx = -1*lowx;
		int axisy = -1*lowy;
		BufferedImage returnimage = new BufferedImage(totalWidth,totalHeight,BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = (Graphics2D) returnimage.getGraphics();
		drawSelf(g,axisx,axisy,flags);
		return returnimage;
	}
	public void drawSelf(Graphics2D g,int x,int y,boolean[] b)
	{
		if(getSpriteData() == null)
			return;
		else if(getSpriteData().getSprite() == null)
			return;
		
		g.setColor(Color.black);
		g.drawString(getSpriteData().getProperty("flags"), 
				Integer.parseInt(getSpriteData().getProperty("xaxis"))+x,
				-1*Integer.parseInt(getSpriteData().getProperty("yaxis"))+y);
		g.setComposite(getSpriteData().getCompositeMode());
		AffineTransform at = AffineTransform.getTranslateInstance(x, y);
		at.concatenate(getSpriteData().getTransform());
		g.drawImage(getSpriteData().getSprite().getBufferedImage(), at, null);
		g.setPaintMode();
		if(getSubFrame()!=null)
		{
			getSubFrame().drawSelf(g,x,y,b);
		}
		Color fillcolor=Color.black,boxcolor=Color.black;
		for(int n = 0;n < numboxes;n++)
		{
			Rectangle box = parent.getBox(boxes[n]);
			int flag = ((ArcanaBox)box).getTypeFlag();
			switch(flag)
			{
				case 0: fillcolor = new Color(255,255,255,64);
				boxcolor = new Color(255,255,255,255);
				if(!b[0]) continue; break;
				case 1: 
				case 2:
				case 3: fillcolor = new Color(0,0,255,64);
				boxcolor = new Color(0,0,255,255);
				if(!b[1]) continue; break;
				
				case 4: fillcolor = new Color(255,255,0,64);
				boxcolor = new Color(255,255,0,255);
				if(!b[3]) continue; break;
				
				case 5: fillcolor = new Color(255,128,0,64);
				boxcolor = new Color(255,128,0,255);
				if(!b[2]) continue; break;
				
				case 6: fillcolor = new Color(0,128,128,64);
				boxcolor = new Color(0,128,128,255);
				if(!b[4]) continue; break;
				
				case 40:
				case 50:
				case 52:
				case 59:
				case 62:
				case 63:
				case 8: fillcolor = new Color(255,0,0,64);
				boxcolor = new Color(255,0,0,255);
				if(!b[2]) continue; break;
				
				default: fillcolor = new Color(255,0,0,128);
				boxcolor = new Color(255,0,0,255);
				if(!b[5]) continue; break;
			}
			//box.setLocation(x, y);
			g.setColor(fillcolor);
			g.fillRect((int)(box.getX())+x,(int)(box.getY())+y,
					(int)(box.getWidth()),(int)(box.getHeight()));
			g.setColor(boxcolor);
			g.drawRect((int)(box.getX())+x,(int)(box.getY())+y,
					(int)(box.getWidth()),(int)(box.getHeight()));
			
			g.setColor(Color.black);
			/*if(flag==0 || misc[1]!=0 || misc[2]!=0 || misc[3]!=0)
			{
				g.drawString(String.format("%02d %02d %02d",misc[1],misc[2],misc[3]),(int)(box.getX())+x-10,(int)(box.getY())+y);
			}*/
		}
		g.setColor(new Color(0,255,0,128));
		g.fillRect(throwBox[0]+x,throwBox[1]+y,
				throwBox[2],throwBox[3]);
		g.setColor(new Color(0,255,0,255));
		g.drawRect(throwBox[0]+x,throwBox[1]+y,
				throwBox[2],throwBox[3]);
	}
	public void drawInfo(Graphics2D g,int x, int y)
	{
		//g.setColor(Color.green);
		//g.drawString(
		//		String.format("%s, %s",getSpriteData().getProperty("xaxis"),getSpriteData().getProperty("yaxis")),
		//		x, y+20);
		byte[] data = getDebug();
		if(damage != 0)
		{
			g.setColor(Color.red);
			g.drawString(String.format("%d Damage",damage), 5, 149);
		}
		g.setColor(Color.black);
		if(velflag == 1)
		{
			g.drawString("Full Stop", 400, 160);
		}
		if(velflag == 3)
		{
			g.drawString(String.format("X Velocity   %4g",
				   xvel), 400, 160);
			g.drawString(String.format("Y Velocity   %4g",
				   yvel), 400, 171);
			g.drawString(String.format("X Acceleration   %4g",
					   xacc), 400, 182);
			g.drawString(String.format("Y Acceleration   %4g",
					   yacc), 400, 193);
		}
		if((data[0]&4) == 4)
		{
			g.drawString("Unknown", 5, 149);
		}
		if((data[1]&128) == 128)
		{
			g.drawString("Special Cancel", 5, 160);
		}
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
		if((data[1]&1) == 1)
		{
			g.drawString("Recovering", 5, 204);
		}
		if((data[2]&16) == 16)
		{
			g.drawString("Counterhit", 5, 215);
		}
		if((data[3]&128) == 128)
		{
			g.drawString("No Burst", 5, 226);
		}
		if((data[3]&64) == 64)
		{
			g.drawString("Grab", 5, 237);
		}
		if((data[3]&2) == 2)
		{
			g.drawString("Unclashable", 5, 248);
		}
		if((data[4]&4) == 4)
		{
			g.drawString("Unknown2", 5, 259);
		}
		for(int n = 0;n < numboxes;n++)
		{
			Rectangle box = parent.getBox(boxes[n]);
			byte[] misc = ((ArcanaBox)box).getMisc();
			int flag = ((ArcanaBox)box).getTypeFlag();
			
			if(flag > 6 || misc[1]!=0 || misc[2]!=0 || misc[3]!=0)
			{
				g.drawString(String.format("%02d - %02d %02d %02d",flag,misc[1],misc[2],misc[3]),(int)(box.getX())+x-10,(int)(box.getY())+y);
			}
			if(misc[0] != 0)
			{
				g.setColor(new Color(255,0,0,128));
				g.drawString(String.format("%d Damage",misc[0]*100), 5, 149);
			}
		}
	}
	public void setThrowBox(short x,short y, short width, short height) {
		throwBox[0] = x;
		throwBox[1] = y-height;
		throwBox[2] = width;
		throwBox[3] = height;
	}
}
