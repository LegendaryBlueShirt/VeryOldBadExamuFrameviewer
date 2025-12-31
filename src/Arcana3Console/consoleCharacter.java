package Arcana3Console;

import java.nio.ByteBuffer;

public interface consoleCharacter {
	PACLoader getSpriteArchive();
	PACLoader getSpriteArchive2();
	ByteBuffer getAnimationFile();
	PACLoader getPaletteArchive();
	ByteBuffer getSpriteTable();
	PACLoader getPaletteArchive2();
	ByteBuffer getSpriteTable2();
	String getName();
}
