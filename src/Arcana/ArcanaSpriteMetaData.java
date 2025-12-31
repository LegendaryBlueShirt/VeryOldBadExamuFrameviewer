package Arcana;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.awt.image.ColorModel;
import java.awt.image.IndexColorModel;
import java.math.BigInteger;

import Generic.SpriteMetaData;
import Util.BlendComposite;
import Util.SubtractiveComposite;

public class ArcanaSpriteMetaData extends SpriteMetaData {
	public BufferedImage getBufferedImage(int axisx,int axisy,int w,int h)
	{
		if(sprite == null)
			return null;
		BufferedImage temp = sprite.getBufferedImage();
		BufferedImage returnimg;
		ColorModel cm = temp.getColorModel();
		if(cm instanceof IndexColorModel)
		{
			returnimg = new BufferedImage(w,h,BufferedImage.TYPE_BYTE_INDEXED,(IndexColorModel)cm);
		}
		else
		{
			returnimg = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
		}
		Graphics2D g = (Graphics2D) returnimg.getGraphics();
		g.setTransform(AffineTransform.getTranslateInstance(axisx, axisy));
		g.drawImage(getSprite().getBufferedImage(), getTransform(), null);
		
		return returnimg;
	}
	public BufferedImage getBufferedImage()
	{
		return getBufferedImage(768,768,1536,1536);
	}
	public int getXAxis()
	{
		return Integer.parseInt(getProperty("xaxis"));
	}
	public int getYAxis()
	{
		return Integer.parseInt(getProperty("yaxis"));
	}
	public AffineTransform getTransform()
	{
		double xscale = 1.0;
		double yscale = 1.0;
		if(getProperty("xscale") != null)
			xscale = Double.parseDouble(getProperty("xscale"));
		if(getProperty("yscale") != null)
			yscale = Double.parseDouble(getProperty("yscale"));
		
		AffineTransform at = AffineTransform.getTranslateInstance(getXAxis(), -1*getYAxis());
		at.concatenate(AffineTransform.getScaleInstance(xscale, yscale));
		
		int flag = Integer.parseInt(getProperty("flags"));
		
		if((flag&28) == 4)
		{
			at.concatenate(AffineTransform.getRotateInstance(Math.PI/2));
			at.concatenate(AffineTransform.getTranslateInstance(0, -sprite.getHeight()));
			at.concatenate(AffineTransform.getScaleInstance(1, -1));
			at.concatenate(AffineTransform.getTranslateInstance(0, -sprite.getHeight()));
		}
		if((flag&28) == 8)
		{
			at.concatenate(AffineTransform.getScaleInstance(1, -1));
			at.concatenate(AffineTransform.getTranslateInstance(0, -sprite.getHeight()));
		}
		if((flag&28) == 12)
		{
			at.concatenate(AffineTransform.getRotateInstance(Math.PI/2));
			at.concatenate(AffineTransform.getTranslateInstance(0, -sprite.getHeight()));
		}
		if((flag&28) == 20)
		{
			at.concatenate(AffineTransform.getRotateInstance(-Math.PI/2));
			at.concatenate(AffineTransform.getTranslateInstance(-sprite.getWidth(), 0));
		}
		if((flag&28) == 16)
		{
			at.concatenate(AffineTransform.getScaleInstance(-1, 1));
			at.concatenate(AffineTransform.getTranslateInstance(-sprite.getWidth(), 0));
		}
		if((flag&28) == 24)
		{
			at.concatenate(AffineTransform.getScaleInstance(-1, -1));
			at.concatenate(AffineTransform.getTranslateInstance(-sprite.getWidth(), -sprite.getHeight()));
		}
		if((flag&28) == 28)
		{
			at.concatenate(AffineTransform.getRotateInstance(Math.PI/2));
			at.concatenate(AffineTransform.getTranslateInstance(0, -sprite.getHeight()));
			at.concatenate(AffineTransform.getScaleInstance(-1, 1));
			at.concatenate(AffineTransform.getTranslateInstance(-sprite.getWidth(), 0));	
		}
		
		getTransformExtra(at);
		
		return at;
	}
	
	private void getTransformExtra(AffineTransform at) {
		String m = getProperty("misc");
		if(m == null)
			return;
		byte[] miscBytes = new byte[(m.length()-2)/2];
		for(int n = 0;n < miscBytes.length;n++) {
			miscBytes[n] = (byte) Short.parseShort(m.substring(2+n*2,4+n*2),16);
		}
		//System.out.println(String.format("%#050X", new BigInteger(miscBytes)));
		//if((miscBytes[11]&1) == 1) {
			//System.out.println("Rotating!");
		double angle = ((miscBytes[16]&0xff) | ((miscBytes[17]&0xff)<<8))*Math.PI/180;
		if(angle != 0) {
			at.concatenate(AffineTransform.getRotateInstance(angle));
			//sprite.getWidth()*Math.cos(angle);
			at.concatenate(AffineTransform.getTranslateInstance(0, sprite.getHeight()*Math.sin(angle)));
		}
		//}
	}
	
	public Composite getCompositeMode()
	{
		int flag = Integer.parseInt(getProperty("flags"));
		int mult = Integer.parseInt(getProperty("multiplier"));
		if((flag&2) == 2)
			if((getSprite()!=null) && (getSprite().bits()!=16))
				return BlendComposite.getAdditiveInstance(mult);
			else
				return BlendComposite.getAlphaInstance(mult);
		if((flag&64) == 64)
			return SubtractiveComposite.getInstance();
		return AlphaComposite.SrcOver;
		
	}
}
