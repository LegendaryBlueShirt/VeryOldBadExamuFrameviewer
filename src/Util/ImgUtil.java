package Util;

import java.awt.image.DataBuffer;
import java.awt.image.DataBufferByte;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;

public class ImgUtil {
	final public static int[] mask565 = {0xF800,0x7E0,0x1F};
	final public static int[] mask555 = {0x7C00,0x3E0,0x1F};
	final public static int[] mask4444 = {0xF000,0x0F00,0x00F0,0x000F};
	public static int pix565toARGB(int input)
	{
		//Code stolen from MSDN sue me.
		int red_value = (input & mask565[0]) >> 11;
		int green_value = (input & mask565[1]) >> 5;
		int blue_value = (input & mask565[2]);
		int red   = red_value << 3 | red_value >> 2;
		int green = green_value << 2 | green_value >> 4;
		int blue  = blue_value << 3 | blue_value >> 2;
		return (0xff000000)|(red<<16)|(green<<8)|blue;
	}
	public static int pix555toARGB(int input)
	{
		//Code stolen from MSDN sue me.
		int alpha = input>>15;
		if(alpha == 1)
			alpha = 0xff000000;
		int red = (input >> 10)&0x1F;
		int green = (input >> 5)&0x1F;
		int blue = input & 0x1F;
		red   = red << 3 | red >> 2;
		green = green << 3 | green >> 2;
		blue  = blue << 3 | blue >> 2;
		return alpha|(red<<16)|(green<<8)|blue;
	}
	public static int pix4444toARGB(int input)
	{
		//Code stolen from MSDN sue me.
		int alpha = (input & mask4444[0]) >> 12;
		int red = (input & mask4444[1]) >> 8;
		int green = (input & mask4444[2]) >> 4;
		int blue = (input & mask4444[3]);
		alpha = (alpha << 4) | alpha;
		red   = (red << 4) | red;
		green = (green << 4) | green;
		blue  = (blue << 4) | blue;
		return (alpha<<24)|(red<<16)|(green<<8)|blue;
	}
	public static WritableRaster flipRaster(int bytesPerLine, int height, WritableRaster srcData, boolean horizontal, boolean vertical) {
		if(!horizontal && !vertical)
	    	return srcData;
	    byte[] data = (byte[]) srcData.getDataElements(0, 0, bytesPerLine, height, null);
	    byte[] newdata = new byte[data.length];
	    for (int srcY = 0; srcY < height; srcY++) {
	      for (int srcX = 0; srcX < bytesPerLine; srcX++) {
	        int destX = 0, destY = 0, destIndex = 0, srcIndex = 0;
	        if (vertical) {
	        	destY = height - srcY - 1;
	        } else {
	        	destY = srcY;
	        }
	        if (horizontal) {
	        	destX = bytesPerLine - srcX - 1;
	        } else {
	        	destX = srcX;
	        }
	        destIndex = (destY * bytesPerLine)
	            + destX;
	        srcIndex = (srcY * bytesPerLine)
	            + srcX;
	        newdata[destIndex] = data[srcIndex];
	      }
	    }
	    // destBytesPerLine is used as scanlinePad to ensure that no padding is
	    // required
	    DataBuffer db = new DataBufferByte(newdata,newdata.length);
	    return Raster.createWritableRaster(srcData.getSampleModel().createCompatibleSampleModel(bytesPerLine, height), db, null);
	  }
	public static WritableRaster rotateRaster(int bytesPerLine, int height, WritableRaster srcData, int angle) {
		if(angle == 0)
	    	return srcData;
	    byte[] data = (byte[]) srcData.getDataElements(0, 0, bytesPerLine, height, null);
	    byte[] newdata = new byte[data.length];
	    for (int srcY = 0; srcY < height; srcY++) {
	      for (int srcX = 0; srcX < bytesPerLine; srcX++) {
	        int destX = 0, destY = 0, destIndex = 0, srcIndex = 0;
	        switch(angle)
	        {
	        	case 90:
	        		destX = srcY;
	        		destY = bytesPerLine - srcX - 1;
	        		break;
	        	case 180:
	        		destX = bytesPerLine - srcX - 1;
	        		destY = height - srcY - 1;
	        		break;
	        	case 270:
	        		destX = height - srcY - 1;
	        		destY = srcX;
	        		break;
	        }
	        srcIndex = (srcY * bytesPerLine)
            	+ srcX;
	        if(angle == 180)
	        {
	        	destIndex = (destY * bytesPerLine)
	            + destX;
	        }
	        else
	        {
	        	destIndex = (destY * height)
	            + destX;
	        }
	        newdata[destIndex] = data[srcIndex];
	      }
	    }
	    // destBytesPerLine is used as scanlinePad to ensure that no padding is
	    // required
	    DataBuffer db = new DataBufferByte(newdata,newdata.length);
	    if(angle == 180)
	    	return Raster.createWritableRaster(srcData.getSampleModel().createCompatibleSampleModel(bytesPerLine, height), db, null);
	    return Raster.createWritableRaster(srcData.getSampleModel().createCompatibleSampleModel(height, bytesPerLine), db, null);
	  }
}
