package Generic;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.geom.AffineTransform;
import java.util.HashMap;

public class SpriteMetaData {
	HashMap<String,String> metaData;
	protected Sprite sprite;
	public SpriteMetaData()
	{
		metaData = new HashMap<String,String>();
		metaData.put("xaxis", "0");
		metaData.put("yaxis", "0");
	}
	public Sprite getSprite() {
		return sprite;
	}
	public void setSprite(Sprite sprite) {
		this.sprite = sprite;
	}
	public String getProperty(String key)
	{
		return metaData.get(key);
	}
	public void setProperty(String key, String value)
	{
		metaData.put(key, value);
	}
	public AffineTransform getTransform()
	{
		return null;
	}
	public Composite getCompositeMode()
	{
		return AlphaComposite.SrcOver;
	}
}
