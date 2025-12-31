package Generic;

import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.WritableRaster;

public abstract class Sprite {
	private String name;
	protected int width,height;
	
	protected WritableRaster raster;
	protected ColorModel colorModel;
	public abstract BufferedImage getBufferedImage();
	
	public String getName()
	{
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public int getWidth() {
		return width;
	}
	public int getHeight() {
		return height;
	}
	public void freeMemory() {
		raster = null;
	}
	public int bits() {
		return 32;
	}
	public String toString()
	{
		return name;
	}
}