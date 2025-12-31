package Generic;

import java.nio.ByteBuffer;

public interface Character {
	ByteBuffer getSpriteFile();
	ByteBuffer getSpriteFile2();
	ByteBuffer getSpriteFile3();
	ByteBuffer getSpriteFile4();
	ByteBuffer getAnimationFile();
	ByteBuffer getPaletteFile();
	ByteBuffer getSpriteTable();
	ByteBuffer getPaletteFile2();
	ByteBuffer getSpriteTable2();
	ByteBuffer getPaletteFile3();
	ByteBuffer getSpriteTable3();
	ByteBuffer getPaletteFile4();
	ByteBuffer getSpriteTable4();
	boolean hasExtra();
	String getName();
}
