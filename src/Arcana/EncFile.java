package Arcana;

import java.awt.image.ColorModel;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import Generic.SpriteBank;

public class EncFile extends AgiFile {

	byte[] data;
	SpriteBank parent;
	EncFile(ByteBuffer mb) {
		super(mb);
		// TODO Auto-generated constructor stub
	}
	EncFile(ByteBuffer mb,int length) {
		super(mb,length);
		// TODO Auto-generated constructor stub
	}
	public void setParent(SpriteBank p)
	{
		parent = p;
	}
	public ColorModel getPalette(int n)
	{
		return parent.getPalette(n);
	}
	public void loadFile(ByteBuffer mb,int length) {
		
		int truestart = mb.position();
		mb.order(ByteOrder.LITTLE_ENDIAN);
		// this is the stupidest RLE compression format i have ever seen.
		// and i've seen some idiotic ones.
		
		byte[] tag = new byte[16];
		mb.get(tag);
		//String compressed = new String(tag);
		
		//System.out.println(compressed);
		
		int[] tile_pointers = new int[1024];//(data + 0x10);
		for(int n = 0;n < tile_pointers.length;n++)
		{
			tile_pointers[n] = mb.getInt();
		}
		
		int size = length;
		if (tile_pointers[tile_pointers.length-1] > size) {
			return;
		}
		
		byte[] tile_info = new byte[1024];
		mb.get(tile_info);
		
		byte[] skip = new byte[1024];
		mb.get(skip);
		
		byte[] tile_pal_lookup = new byte[tile_pointers[0]-(mb.position()-truestart)];
		mb.get(tile_pal_lookup);
		
		int start = mb.position()-truestart;
		byte[] data = new byte[length-start];
		mb.get(data);
		
		
		height = 512;
		width = 512;
		byte[] tile_data = new byte[height*width];
		
		for (int i = 0; i < tile_pointers.length; ++i) {
			if(skip[i]== 0)
				continue;
			byte[] pixels = new byte[256];
			
			int px = 0;
			int px_end = (16 * 16);
			
			int s = tile_pointers[i]-start;
			
			int s_end;
			if (i < tile_pointers.length-1) {
				s_end = tile_pointers[i+1] - start;
			} else {
				s_end = size-start;
			}
			if ((tile_info[i]&0xff) == 0x80) {
				// 8bpp
				while (s < s_end) {
					int count = data[s++]&0xff;
					if (count > 0x80) {
						count -= 0x80;
						
						while (count-- > 0 && s < s_end && px < px_end) {
							pixels[px++] = data[s++];
						}
					} else {
						if (s >= s_end) {
							break;
						}
						
						byte value = data[s++];
						
						while (count-- > 0 && px < px_end) {
							pixels[px++] = value;
						}
					}
				}
			} else {
				// 4bpp, lookup table
				int lookup = (tile_info[i]&0xff) * 16;
				--px_end; // optimization: to prevent (px+1) < px_end
				
				while (s < s_end) {
					int count = data[s++]&0xff;
					
					if (count > 0x80) {
						count -= 0x80;
						
						while (count-- > 0 && s < s_end && px < px_end) {
							byte v1 = tile_pal_lookup[lookup+(data[s] & 0xf)];
							byte v2 = tile_pal_lookup[lookup+((data[s]&0xf0) >> 4)];
							++s;
							
							pixels[px++] = v1;
							pixels[px++] = v2;
						}
					} else {
						if (s >= s_end) {
							break;
						}

						byte v1 = tile_pal_lookup[lookup+(data[s] & 0xf)];
						byte v2 = tile_pal_lookup[lookup+((data[s]&0xf0) >> 4)];
						
						++s;
						
						while (count-- > 0 && px < px_end) {
							pixels[px++] = v1;
							pixels[px++] = v2;
						}
					}
				}
			}
			int tilesize = 16;
			int numtiles = width/tilesize;
			// copy pixels to tile data
			int dpx = ((i/numtiles)*tilesize*width) + ((i%numtiles)*tilesize);
			px = 0;
			
			for (int j = 0; j < tilesize; ++j) {
				for (int k = 0; k < tilesize; ++k) {
					tile_data[dpx++] = pixels[px++];
				}
				dpx += width - tilesize;
			}
		}
		this.data = tile_data;
	}
	public byte[] getData(int x,int y, int tw,int th) {
		byte[] array = new byte[tw*th];
		for(int n = 0;n < th;n++)
		{
			System.arraycopy(data, x+(y+n)*width, array, n*tw, tw);
		}
		return array;
	}
}
