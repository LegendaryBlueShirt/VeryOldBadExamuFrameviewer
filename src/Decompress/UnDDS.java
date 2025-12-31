package Decompress;

import java.io.BufferedReader;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;

import Util.FileTools;

/* -----------------------------------------------------------------------------

Copyright (c) 2006 Simon Brown                          si@sjbrown.co.uk

Permission is hereby granted, free of charge, to any person obtaining
a copy of this software and associated documentation files (the 
"Software"), to	deal in the Software without restriction, including
without limitation the rights to use, copy, modify, merge, publish,
distribute, sublicense, and/or sell copies of the Software, and to 
permit persons to whom the Software is furnished to do so, subject to 
the following conditions:

The above copyright notice and this permission notice shall be included
in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS
OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF 
MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY 
CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, 
TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE 
SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

-------------------------------------------------------------------------- */

public class UnDDS {
	static final int kDxt1 = ( 1 << 0 );
	static final int kDxt3 = ( 1 << 1 ); 
	static final int kDxt5 = ( 1 << 2 ); 
	
	static final int kColourClusterFit = ( 1 << 3 );
	static final int kColourRangeFit	= ( 1 << 4 );
	static final int kColourMetricPerceptual = ( 1 << 5 );
	static final int kColourMetricUniform = ( 1 << 6 );
	static final int kWeightColourByAlpha = ( 1 << 7 );
	static final int kColourIterativeClusterFit = ( 1 << 8 );
	
	static int FixFlags( int flags )
	{
		// grab the flag bits
		int method = flags & ( kDxt1 | kDxt3 | kDxt5 );
		int fit = flags & ( kColourIterativeClusterFit | kColourClusterFit | kColourRangeFit );
		int metric = flags & ( kColourMetricPerceptual | kColourMetricUniform );
		int extra = flags & kWeightColourByAlpha;
		
		// set defaults
		if( method != kDxt3 && method != kDxt5 )
			method = kDxt1;
		if( fit != kColourRangeFit )
			fit = kColourClusterFit;
		if( metric != kColourMetricUniform )
			metric = kColourMetricPerceptual;
			
		// done
		return method | fit | metric | extra;
	}
	
	static void decompressAlphaDxt3(final byte[] rgba, final byte[] block, final int offset) {
		// unpack the alpha values pairwise
		for ( int i = 0; i < 8; ++i ) {
			// quantise down to 4 bits
			final int quant = (block[offset + i] & 0xFF);

			// unpack the values
			int lo = quant & 0x0f;
			int hi = quant & 0xf0;

			// convert back up to bytes
			rgba[8 * i + 3] = (byte)(lo | (lo << 4));
			rgba[8 * i + 7] = (byte)(hi | (hi >> 4));
		}
	}
	
	static void decompressAlphaDxt5(final byte[] rgba, final byte[] block, final int offset) {
		// get the two alpha values
		final int alpha0 = (block[offset + 0] & 0xFF);
		final int alpha1 = (block[offset + 1] & 0xFF);

		// compare the values to build the codebook
		final int[] codes = new int[8];

		codes[0] = alpha0;
		codes[1] = alpha1;
		if ( alpha0 <= alpha1 ) {
			// use 5-alpha codebook
			for ( int i = 1; i < 5; ++i )
				codes[1 + i] = ((5 - i) * alpha0 + i * alpha1) / 5;
			codes[6] = 0;
			codes[7] = 255;
		} else {
			// use 7-alpha codebook
			for ( int i = 1; i < 7; ++i )
				codes[1 + i] = ((7 - i) * alpha0 + i * alpha1) / 7;
		}

		// decode the indices
		final int[] indices = new int[16];

		int src = 2;
		int dest = 0;
		for ( int i = 0; i < 2; ++i ) {
			// grab 3 bytes
			int value = 0;
			for ( int j = 0; j < 3; ++j ) {
				int b = (block[offset + src++] & 0xFF);
				value |= (b << 8 * j);
			}

			// unpack 8 3-bit values from it
			for ( int j = 0; j < 8; ++j ) {
				int index = (value >> 3 * j) & 0x7;
				indices[dest++] = index;
			}
		}

		// write out the indexed codebook values
		for ( int i = 0; i < 16; ++i )
			rgba[4 * i + 3] = (byte)codes[indices[i]];
	}

	static void DecompressColour(final byte[] rgba, final byte[] block, final int offset, final boolean isDXT1) {
		// unpack the endpoints
		final int[] codes = new int[16];

		final int a = unpack565(block, offset, codes, 0);
		final int b = unpack565(block, offset + 2, codes, 4);

		// generate the midpoints
		for ( int i = 0; i < 3; ++i ) {
			final int c = codes[i];
			final int d = codes[4 + i];

			if ( isDXT1 && a <= b ) {
				codes[8 + i] = (c + d) / 2;
				codes[12 + i] = 0;
			} else {
				codes[8 + i] = (2 * c + d) / 3;
				codes[12 + i] = (c + 2 * d) / 3;
			}
		}

		// fill in alpha for the intermediate values
		codes[8 + 3] = 255;
		codes[12 + 3] = (isDXT1 && a <= b) ? 0 : 255;

		// unpack the indices
		final int[] indices = new int[16];

		for ( int i = 0; i < 4; ++i ) {
			final int index = 4 * i;
			final int packed = (block[offset + 4 + i] & 0xFF);

			indices[index + 0] = packed & 0x3;
			indices[index + 1] = (packed >> 2) & 0x3;
			indices[index + 2] = (packed >> 4) & 0x3;
			indices[index + 3] = (packed >> 6) & 0x3;
		}

		// store out the colours
		for ( int i = 0; i < 16; ++i ) {
			final int index = 4 * indices[i];
			for ( int j = 0; j < 4; ++j )
				rgba[4 * i + j] = (byte)codes[index + j];
		}
	}

	private static int unpack565(final byte[] packed, final int pOffset, final int[] colour, final int cOffset) {
		// build the packed value
		int value = (packed[pOffset + 0] & 0xff) | ((packed[pOffset + 1] & 0xff) << 8);

		// get the components in the stored range
		int red = (value >> 11) & 0x1f;
		int green = (value >> 5) & 0x3f;
		int blue = value & 0x1f;

		// scale up to 8 bits
		colour[cOffset + 0] = (red << 3) | (red >> 2);
		colour[cOffset + 1] = (green << 2) | (green >> 4);
		colour[cOffset + 2] = (blue << 3) | (blue >> 2);
		colour[cOffset + 3] = 255;

		// return the value
		return value;
	}
	static void DecompressDDS( byte[] rgba, byte[] block, int offset, int flags )
	{
		// fix any bad flags
		flags = FixFlags( flags );

		int colourBlock = offset;
		int alphaBlock = offset;
		// get the block locations
		if( ( flags & ( kDxt3 | kDxt5 ) ) != 0 )
			colourBlock += 8;

		// decompress colour
		DecompressColour( rgba, block,colourBlock, ( flags & kDxt1 ) != 0 );

		// decompress alpha separately if necessary
		if( ( flags & kDxt3 ) != 0 )
			decompressAlphaDxt3( rgba, block, alphaBlock );
		else if( ( flags & kDxt5 ) != 0 )
			decompressAlphaDxt5( rgba, block, alphaBlock );
	}
	static void DecompressImage( byte[] rgba, int width, int height, byte[] blocks, int offset, int flags )
	{
		// fix any bad flags
		//flags = FixFlags( flags );

		// initialise the block input
		//u8 const* sourceBlock = reinterpret_cast< u8 const* >( blocks );
		int bytesPerBlock = ( ( flags & kDxt1 ) != 0 ) ? 8 : 16;
		// loop over blocks
		for( int y = 0; y < height; y += 4 )
		{
			for( int x = 0; x < width; x += 4 )
			{
				// decompress the block
				byte[] targetRgba = new byte[4*16];
				DecompressDDS( targetRgba, blocks, offset, flags );
				
				// write the decompressed pixels to the correct image locations
				//u8 const* sourcePixel = targetRgba;
				int sourcePixel = 0;
				for( int py = 0; py < 4; ++py )
				{
					for( int px = 0; px < 4; ++px )
					{
						// get the target location
						int sx = x + px;
						int sy = y + py;
						if( sx < width && sy < height )
						{
							//u8* targetPixel = rgba + 4*( width*sy + sx );
							
							// copy the rgba value
							for( int i = 0; i < 4; ++i )
							{
								rgba[4*(width*sy+sx)+i] = targetRgba[sourcePixel++];
								//*targetPixel++ = *sourcePixel++;
							}
						}
						else
						{
							// skip this pixel as its outside the image
							sourcePixel += 4;
						}
					}
				}
				
				// advance
				offset += bytesPerBlock;
			}
		}
	}
	public static byte[] decompress(byte[] bytes) throws Exception
	{
		return decompress(bytes,0);
	}
	public static byte[] decompress(byte[] bytes,int offset) throws Exception
	{
		int magic = getInt(bytes,offset+0);
		int check = 542327876;
		if(magic != check)
		{
			throw(new Exception("Not a DDS file."));
		}
		int dwSize = getInt(bytes,offset+4);
		if(dwSize != 124)
		{
			throw(new Exception("Invalid DDS Header."));
		}
		int dwHeight = getInt(bytes,offset+12);
		int dwWidth = getInt(bytes,offset+16);
		byte[] rgba = new byte[4*dwHeight*dwWidth];
		DecompressImage(rgba,dwWidth,dwHeight,bytes,offset+128,kDxt1); //We are going to assume DXT1.
		return rgba;
	}
	public static byte[] decompress(byte[] bytes,int offset, int width, int height) throws Exception
	{
		int dwHeight = height;
		int dwWidth = width;
		byte[] rgba = new byte[4*dwHeight*dwWidth];
		DecompressImage(rgba,dwWidth,dwHeight,bytes,offset,kDxt1); //We are going to assume DXT1.
		return rgba;
	}
	public static byte[] decompress(ByteBuffer mb) throws Exception
	{
		int magic = mb.getInt();
		int check = 542327876;
		if(magic != check)
		{
			throw(new Exception("Not a DDS file."));
		}
		int dwSize = mb.getInt();
		if(dwSize != 124)
		{
			throw(new Exception("Invalid DDS Header."));
		}
		int dwHeaderFlags = mb.getInt();
		int dwHeight = mb.getInt();
		int dwWidth = mb.getInt();
		int dwPitchOrLinearSize = mb.getInt();
		int dwDepth = mb.getInt();
		int dwMipMapCount = mb.getInt();
		int[] dwReserved1 = new int[11];
		for(int n = 0;n < 11;n++)
			dwReserved1[n] = mb.getInt();
		int[] DDS_PIXELFORMAT = new int[8];
		for(int n = 0;n < 8;n++)
			DDS_PIXELFORMAT[n] = mb.getInt();
		int dwSurfaceFlags = mb.getInt();
		int dwCubemapFlags = mb.getInt();
		int[] dwReserved2 = new int[3];
		for(int n = 0;n < 3;n++)
			dwReserved2[n] = mb.getInt();
		byte[] rgba = new byte[4*dwHeight*dwWidth];
		byte[] data = new byte[dwHeight*dwWidth/2];
		mb.get(data);
		DecompressImage(rgba,dwWidth,dwHeight,data,0,kDxt1); //We are going to assume DXT1.
		return rgba;
	}
	static int getInt(byte[] buffer, int offset)
	{
		return 	(buffer[offset]	&	0xff) |
				(buffer[offset+1]	&	0xff)	<<	8 |
				(buffer[offset+2]	&	0xff)	<<	16 |
				(buffer[offset+3]	&	0xff)	<<	24;
	}
	public static void main(String[] args)throws IOException
	{
		String filename;
		if(args.length > 0)
		{
			filename = args[0];
		}
		else
		{
			BufferedReader br = new BufferedReader(new InputStreamReader(System.in));
			filename = br.readLine();
		}
		byte[] buffer = null;
		try{
			buffer = UnDDS.decompress(FileTools.openFile(filename));
		}
		catch(Exception e)
		{
			e.printStackTrace();
		}
		FileOutputStream fos = new FileOutputStream("output.raw");
		fos.write(buffer);
		fos.close();
	}
}
