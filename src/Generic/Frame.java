package Generic;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.math.BigInteger;

public class Frame {
	Frame subFrame;
	SpriteMetaData spriteData;
	boolean isSubFrame = false;
	byte[] debug;
	int duration,before,total;
	public int getDuration() {
		return duration;
	}
	public void setTotalTime(int time) {
		this.total = time;
	}
	public int getTotalTime() {
		return total;
	}
	public void setBeforeTime(int time) {
		this.before = time;
	}
	public int getBeforeTime() {
		return before;
	}
	public void setDuration(int duration) {
		this.duration = duration;
	}

	public boolean isSubFrame() {
		return isSubFrame;
	}

	public void setSubFrame(boolean isSubFrame) {
		this.isSubFrame = isSubFrame;
	}
	public Frame getSubFrame() {
		return subFrame;
	}
	public void setSubFrame(Frame subframe) {
		this.subFrame = subframe;
	}
	public void setSpriteData(SpriteMetaData spriteData) {
		this.spriteData = spriteData;
	}
	public SpriteMetaData getSpriteData() {
		return spriteData;
	}
	public void drawSelf(Graphics2D g,int x,int y, boolean[] b) {
		g.drawImage(spriteData.getSprite().getBufferedImage(), x, y, null);
	}
	public void drawInfo(Graphics2D g,int x, int y)
	{
		
	}
	public void drawDebug(Graphics2D g, int x, int y) {
		g.setColor(Color.black);
		g.drawString(String.format("%#X", new BigInteger(getDebug())),x,y);
	}
	public BufferedImage getIdealCanvas(boolean[] flags)
	{
		BufferedImage bi = new BufferedImage(spriteData.getSprite().getWidth(),spriteData.getSprite().getHeight(),BufferedImage.TYPE_INT_ARGB);
		drawSelf((Graphics2D) bi.getGraphics(),0,0,null);
		return bi;
	}
	public void setDebug(byte[] b)
	{
		this.debug = b;
	}
	public byte[] getDebug()
	{
		return debug;
	}
}
