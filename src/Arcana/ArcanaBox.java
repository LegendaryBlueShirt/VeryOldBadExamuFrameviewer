package Arcana;

import java.awt.Rectangle;

public class ArcanaBox extends Rectangle
{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	int typeFlag;
	byte[] misc;
	public int getTypeFlag() {
		return typeFlag;
	}
	public void setTypeFlag(int typeFlag) {
		this.typeFlag = typeFlag;
	}
	public byte[] getMisc() {
		return misc;
	}
	public void setMisc(byte[] misc) {
		this.misc = misc;
	}
	public ArcanaBox(int x,int y,int width,int height, int type, byte[] misc)
	{
		super(x,-1*(y+height),width,height);
		this.typeFlag=type;
		this.misc = misc;
	}
}
