package Generic;

import java.awt.image.ColorModel;
import java.awt.image.IndexColorModel;
import java.util.ArrayList;

public class SpriteBank {
	public ArrayList<Sprite> getSprites()
	{
		return null;
	}
	public ArrayList<IndexColorModel> getPalettes() {
		return null;
	}
	public byte[] getData(long offset, int size)
	{
		return null;
	}
	public ColorModel getPalette(int index)
	{
		return ColorModel.getRGBdefault();
	}
	public void setPalette(int index)
	{
		
	}
	public int getMaxPalettes()
	{
		return 0;
	}
}
