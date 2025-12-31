package Arcana;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class ArxFile {
	
	public static AgiFile[] unArx(ByteBuffer bb)
	{
		bb.order(ByteOrder.LITTLE_ENDIAN);
		bb.position(0x20);
		int count = bb.getInt();
		int base = bb.getInt();
    
    	subFile[] files = new subFile[count];
    	for(int n = 0;n < count;n++)
    	{
    		byte[] namebuffer = new byte[32];
    		bb.get(namebuffer);
    		files[n] = new subFile(namebuffer,bb.getInt(),bb.getInt());
    	}
    	AgiFile[] images = new AgiFile[count];
    	for(int n = 0;n < count;n++)
    	{
    		bb.position(base+files[n].getPos());
    		if(files[n].getName().contains(".AGI"))
    			images[n] = new AgiFile(bb,files[n].getSize());
    		else if(files[n].getName().contains(".ENC"))
    			images[n] = new EncFile(bb,files[n].getSize());
    		else if(files[n].getName().contains(".ENV"))
    			images[n] = new EnvFile(bb,files[n].getSize());
    	}
    	return images;
	}
}
class subFile {
	private String name;
	private int size;
	private int pos;
	subFile(byte[] fname,int size,int pos)
	{
		this.name = new String(fname);
		this.size = size;
		this.pos = pos;
	}
	public String getName() {
		return name;
	}
	public int getSize() {
		return size;
	}
	public int getPos() {
		return pos;
	}
}