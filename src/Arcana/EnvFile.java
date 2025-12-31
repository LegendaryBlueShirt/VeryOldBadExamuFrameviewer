package Arcana;

import java.awt.image.ColorModel;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

import Generic.SpriteBank;

public class EnvFile extends AgiFile {
		byte[] data;
		int width,height,texnum;
		SpriteBank parent;
		EnvFile(ByteBuffer mb, int length)
		{
			super(mb,length);
		}
		EnvFile(ByteBuffer mb)
		{
			super(mb);
		}
		public void setParent(SpriteBank s)
		{
			parent = s;
		}
		public ColorModel getPalette(int n)
		{
			return parent.getPalette(n);
		}
		public int bits()
		{
			return 8;
		}
		public void loadFile(ByteBuffer mb, int length) {
			mb.order(ByteOrder.LITTLE_ENDIAN); //Just in case it isn't already.
			byte[] identifier = new byte[16];
			//Should be "CVQ 512" or "CVQ 256"
			mb.get(identifier);
			String id = new String(identifier);
			width = mb.getChar();
			height = mb.getChar();
			byte[] filler = new byte[12];
			mb.get(filler);
			if(id.contains("256"))
			{
				loadFile256(mb,length);
				return;
			}
			int tileSize=16;
			int tilesX = width/tileSize;
			int tilesY = height/tileSize;
			int[] tileTable = new int[tilesX*tilesY]; //Each value represents a 16x16 tile
			data = new byte[width*height*4]; //Ohh boy...
			int highest = 0;
			for(int n = 0;n < tileTable.length;n++)
			{
				tileTable[n] = mb.getInt();
				if(tileTable[n] > highest)
					highest = tileTable[n];
			}
			highest++;
			//int[] paletteLookup = new int[256*4]; //256 entries, 32 bpp, 4 pixels per entry.
			byte[][] paletteLookup = new byte[4][1024];
			for(int n = 0;n < 4;n++)
			{
				mb.get(paletteLookup[n]);
			}
			byte[] tiles = new byte[64*highest]; //Tile Table points to here, which points to palette.
			mb.get(tiles);
			for(int n = 0;n < tileTable.length;n++)
			{
				int lookup = tileTable[n];
				if(lookup == 0xffffffff)
					continue;

				int px = ((n/tilesX)*width*tileSize) + ((n%tilesX)*tileSize); //pointer to output buffer
				
				int src = lookup * 64;
				int quadrant = 0;
				if((n%tilesX) >= (tilesX/2))
					quadrant++;
				if((n/tilesX) >= (tilesY/2))
					quadrant+=2;
				for(int y = 0;y < 8;y++)
				{
					int px2 = px + width;
					for(int m = 0;m < 8;m++)
					{
						int pal = (tiles[src++]&0xff)*4;//Palette Lookup pointer
						
						intToByte(data,px++,paletteLookup[quadrant][pal++]);
						intToByte(data,px2++,paletteLookup[quadrant][pal++]);
						intToByte(data,px++,paletteLookup[quadrant][pal++]);
						intToByte(data,px2++,paletteLookup[quadrant][pal++]);
					}
					
					px += (width*2)- tileSize;
				}
			}
		}
		private void loadFile256(ByteBuffer mb, int length) {
			int tileSize=16;
			int tilesX = width/tileSize;
			int tilesY = height/tileSize;
			int[] tileTable = new int[tilesX*tilesY]; //Each value represents a 16x16 tile
			byte[] idata = new byte[width*height];
			int highest = 0;
			for(int n = 0;n < tileTable.length;n++)
			{
				tileTable[n] = mb.getInt();
				if(tileTable[n] > highest)
					highest = tileTable[n];
			}
			highest++;
			byte[] paletteLookup = new byte[256*4]; //256 entries, 4 pixels per entry.
			mb.get(paletteLookup);
			
			byte[] tiles = new byte[64*highest]; //Tile Table points to here, which points to palette.
			mb.get(tiles);
			for(int n = 0;n < tileTable.length;n++)
			{
				int lookup = tileTable[n];
				if(lookup == 0xffffffff)
					continue;

				int src = tileTable[n] * 8 * 8; //pointer to tiles
				
				int px = ((n/tileSize)*width*tileSize) + ((n%tileSize)*tileSize); //pointer to output buffer
				
				for (int j = 0; j < 8; ++j) {
					int px2 = px + width;
				
					for (int k = 0; k < 8; ++k) {
						int p = (tiles[src++]&0xff) * 4;//Palette Lookup pointer
					
						idata[px++] = paletteLookup[p++];
						idata[px2++] = paletteLookup[p++];
						idata[px++] = paletteLookup[p++];
						idata[px2++] = paletteLookup[p++];
					}
				
					px += (width*2)- tileSize;
				}
			}
			data = new byte[width*height*4];
			for(int y = 0;y < height;y++)
			{
				for(int x = 0;x < width;x++)
				{
					data[x*2+(y*2)*512] = idata[x+y*width];
					data[x*2+1+(y*2)*512] = idata[x+y*width];
					data[x*2+(y*2+1)*512] = idata[x+y*width];
					data[x*2+1+(y*2+1)*512] = idata[x+y*width];
				}
			}
			width*=2;
			height*=2;
		}
		void intToByte(byte[] buffer, int offset, int num)
		{
			buffer[offset]	=	(byte) ((num>>0)&0xff);
			buffer[offset+1]=	(byte) ((num>>8)&0xff);
			buffer[offset+2]=	(byte) ((num>>16)&0xff);
			buffer[offset+3]=	(byte) ((num>>24)&0xff);
		}
		byte[] getData()
		{
			return data;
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
