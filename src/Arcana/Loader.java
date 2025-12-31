package Arcana;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.util.ArrayList;

import javax.swing.JFileChooser;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.filechooser.FileNameExtensionFilter;

import java.awt.Component;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import GUI.FrameViewer;
import Generic.Animation;
import Generic.Character;
import Generic.Loadable;

public class Loader extends Loadable implements ActionListener {
	final int cvmStart = 0x4949b800;
	final int dataStart = 0x1800;
	final int compression = 0x800;
	RandomAccessFile iso;
	boolean loaded = false;
	ActFile anims;
	static Loader assets;
	JMenu boxes;
	
	public enum Characters implements Character {
		HEART		("Heart Aino",new int[]{85,110,135,136}),
		SAKI		("Saki Tsuzura",new int[]{86,111,137,138}),
		KAMUI		("Kamui Tokinomiya",new int[]{87,112,139,140}),
		KONOHA		("Konoha",new int[]{88,113,141,142}),
		MAORI		("Maori Kasuga",new int[]{89,114,143,144}),
		MEIFANG		("Mei-Fang",new int[]{90,115,145,146}),
		LILICA		("Lilica Felchenerow",new int[]{91,116,147,148}),
		LIESELOTTE	("Lieselotte Achenbach",new int[]{92,117,149,150}),
		YORIKO		("Yoriko Yasuzumi",new int[]{93,118,151,152}),
		KIRA		("Kira Daidohji",new int[]{94,119,153,154}),
		FIONA		("Fiona Mayfield",new int[]{95,120,155,156}),
		MILDRED		("Mildred Avallone",new int[]{96,121,157,158}),
		EFFECT		("Effects",new int[]{97,122,159,160}),
		LOVE		("Love - Partinias",new int[]{98,123,161,162}),
		LIGHTNING	("Lightning - Bhanri",new int[]{99,124,163,164}),
		TIME		("Time - Anutpada",new int[]{100,125,165,166}),
		PLANT		("Plant - Moriomoto",new int[]{101,126,167,168}),
		EARTH		("Earth - Ohtsuchi",new int[]{102,127,169,170}),
		FIRE		("Fire - Lang-Gong",new int[]{103,128,171,172}),
		WIND		("Wind - Tempestas",new int[]{104,129,173,174}),
		DARK		("Dark - Gier",new int[]{105,130,175,176}),
		EVIL		("Evil - Dieu Mort",new int[]{106,131,177,178}),
		WATER		("Water - Niptra",new int[]{107,132,179,180}),
		METAL		("Metal - Oreichalkos",new int[]{108,133,181,182}),
		HEARTF		("Full Heart Aino",new int[]{185,210,235,236}),
		SAKIF		("Full Saki Tsuzura",new int[]{186,211,237,238}),
		KAMUIF		("Full Kamui Tokinomiya",new int[]{187,212,239,240}),
		KONOHAF		("Full Konoha",new int[]{188,213,241,242}),
		MAORIF		("Full Maori Kasuga",new int[]{189,214,243,244}),
		MEIFANGF	("Full Mei-Fang",new int[]{190,215,245,246}),
		LILICAF		("Full Lilica Felchenerow",new int[]{191,216,247,248}),
		LIESELOTTEF	("Full Lieselotte Achenbach",new int[]{192,217,249,250}),
		YORIKOF		("Full Yoriko Yasuzumi",new int[]{193,218,251,252}),
		KIRAF		("Full Kira Daidohji",new int[]{194,219,253,254}),
		FIONAF		("Full Fiona Mayfield",new int[]{195,220,255,256}),
		MILDREDF	("Full Mildred Avallone",new int[]{196,221,257,258}),
		EFFECTF		("Full Effects",new int[]{197,222,259,260}),
		LOVEF		("Full Love - Partinias",new int[]{198,223,261,262}),
		LIGHTNINGF	("Full Lightning - Bhanri",new int[]{199,224,263,264}),
		TIMEF		("Full Time - Anutpada",new int[]{200,225,265,266}),
		PLANTF		("Full Plant - Moriomoto",new int[]{201,226,267,268}),
		EARTHF		("Full Earth - Ohtsuchi",new int[]{202,227,269,270}),
		FIREF		("Full Fire - Lang-Gong",new int[]{203,228,271,272}),
		WINDF		("Full Wind - Tempestas",new int[]{204,229,273,274}),
		DARKF		("Full Dark - Gier",new int[]{205,230,275,276}),
		EVILF		("Full Evil - Dieu Mort",new int[]{206,231,277,278}),
		WATERF		("Full Water - Niptra",new int[]{207,232,279,280}),
		METALF		("Full Metal - Oreichalkos",new int[]{208,233,281,282});

		Loader assets = Loader.getInstance();
	    private final int[] offsets;
	    private String name;
	    Characters(String name,int[] offsets) {
	        this.offsets = offsets;
	        this.name = name;
	    }
		public ByteBuffer getSpriteFile() {
			return assets.getFile(offsets[0]);
		}
		public ByteBuffer getAnimationFile() {
			return assets.getFile(offsets[1]);
		}
		public ByteBuffer getPaletteFile() {
			return assets.getFile(offsets[2]);
		}
		public ByteBuffer getSpriteTable() {
			return assets.getFile(offsets[3]);
		}
		public String getName() {
			return name;
		}
		@Override
		public ByteBuffer getSpriteFile2() {
			return null;
		}
		@Override
		public ByteBuffer getPaletteFile2() {
			return null;
		}
		@Override
		public ByteBuffer getSpriteTable2() {
			return null;
		}
		@Override
		public boolean hasExtra() {
			return false;
		}
		@Override
		public ByteBuffer getSpriteFile3() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getSpriteFile4() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getPaletteFile3() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getSpriteTable3() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getPaletteFile4() {
			// TODO Auto-generated method stub
			return null;
		}
		@Override
		public ByteBuffer getSpriteTable4() {
			// TODO Auto-generated method stub
			return null;
		}
	}
	
	public enum ArcanaFiles
	{
		File46("00A.ARX",	0x153540,	0x11747),//These are all stages
		File47("00B.ARX",	0x153540,	0x119ee),
		File48("01A.ARX",	0x153540,	0x11c95),
		File49("01B.ARX",	0x153540,	0x11f3c),
		File50("02A.ARX",	0x153540,	0x121e3),
		File51("02B.ARX",	0x153540,	0x1248a),
		File52("03A.ARX",	0x153540,	0x12731),
		File53("03B.ARX",	0x153540,	0x129d8),
		File54("04A.ARX",	0x153540,	0x12c7f),
		File55("04B.ARX",	0x153540,	0x12f26),
		File56("05A.ARX",	0x153540,	0x131cd),
		File57("05B.ARX",	0x153540,	0x13474),
		File58("06A.ARX",	0x153540,	0x1371b),
		File59("06B.ARX",	0x153540,	0x139c2),
		File60("07A.ARX",	0x153540,	0x13c69),
		File61("07B.ARX",	0x153540,	0x13f10),
		File62("08A.ARX",	0x153540,	0x141b7),
		File63("08B.ARX",	0x153540,	0x1445e),
		File64("09A.ARX",	0x153540,	0x14705),
		File65("09B.ARX",	0x153540,	0x149ac),
		File66("10A.ARX",	0x153540,	0x14c53),
		File67("10B.ARX",	0x153540,	0x14efa),
		File68("11A.ARX",	0x153540,	0x151a1),
		File69("11B.ARX",	0x153540,	0x15448),
		File70("12A.ARX",	0x153540,	0x156ef),
		File71("12B.ARX",	0x153540,	0x15996),
		File154("BMP_LIST.PAL",	0xf800,	0x2b56a), //Ditto on these three
		File155("BMP_LIST_BTL.PAL",	0x5c00,	0x2b589),
		File156("BMP_LIST_DEMO.PAL",	0xe800,	0x2b595),
		File493("I16_0.AGI",	0xf0,	0x37ed7),//Random Crap
		File494("I16_1.AGI",	0xf0,	0x37ed8),
		File495("I16_2.AGI",	0xf0,	0x37ed9),
		File496("I16_3.AGI",	0xf0,	0x37eda),
		File497("I16_512X512.AGI",	0x20070,	0x37edb),
		File498("I256_0.AGI",	0x530,	0x37f1c),
		File499("I256_1.AGI",	0x530,	0x37f1d),
		File500("I256_2.AGI",	0x530,	0x37f1e),
		File501("I256_3.AGI",	0x530,	0x37f1f),
		File600("T00_0.AGI",	0x40430,	0x3af43),
		File601("T00_1.AGI",	0x40430,	0x3afc4),
		File602("T01_0.AGI",	0x40430,	0x3b045),
		File603("T01_1.AGI",	0x40430,	0x3b0c6),
		File604("T02_0.AGI",	0x40430,	0x3b147),
		File605("T02_1.AGI",	0x40430,	0x3b1c8),
		File606("T03_0.AGI",	0x40430,	0x3b249),
		File607("T03_1.AGI",	0x40430,	0x3b2ca),
		File608("T04_0.AGI",	0x40430,	0x3b34b),
		File609("T04_1.AGI",	0x40430,	0x3b3cc),
		File610("T05_0.AGI",	0x40430,	0x3b44d),
		File611("T05_1.AGI",	0x40430,	0x3b4ce),
		File612("T06_0.AGI",	0x40430,	0x3b54f),
		File613("T06_1.AGI",	0x40430,	0x3b5d0),
		File614("T07_0.AGI",	0x40430,	0x3b651),
		File615("T07_1.AGI",	0x40430,	0x3b6d2),
		File616("T08_0.AGI",	0x40430,	0x3b753),
		File617("T08_1.AGI",	0x40430,	0x3b7d4),
		File618("T09_0.AGI",	0x40430,	0x3b855),
		File619("T09_1.AGI",	0x40430,	0x3b8d6),
		File620("T0A_0.AGI",	0x40430,	0x3b957),
		File621("T0A_1.AGI",	0x40430,	0x3b9d8),
		File622("T0B_0.AGI",	0x530,	0x3ba59),
		File623("T0B_1.AGI",	0x40430,	0x3ba5a),
		File642("00.ARX",	0x5d840,	0x15c3d),
		File643("01.ARX",	0x47c40,	0x15cf9),
		File644("02.ARX",	0x5f700,	0x15d89),
		File645("03.ARX",	0x659c0,	0x15e48),
		File646("04.ARX",	0x75d00,	0x15f14),
		File647("05.ARX",	0x6df00,	0x16000),
		File648("06.ARX",	0x6cb00,	0x160dc),
		File649("07.ARX",	0x850c0,	0x161b6),
		File650("08.ARX",	0xa0400,	0x162c1),
		File651("09.ARX",	0x82080,	0x16402),
		File652("10.ARX",	0x7a600,	0x16507),
		File653("11.ARX",	0x59ec0,	0x165fc),
		File654("13.ARX",	0xe880,	0x166b0),
		File655("14.ARX",	0x18000,	0x166ce),
		File656("15.ARX",	0x8c00,	0x166fe),
		File657("16.ARX",	0x8740,	0x16710),
		File658("17.ARX",	0xe480,	0x16721),
		File659("18.ARX",	0x8900,	0x1673e),
		File660("19.ARX",	0xd940,	0x16750),
		File661("20.ARX",	0x7e40,	0x1676c),
		File662("21.ARX",	0x9ac0,	0x1677c),
		File663("22.ARX",	0xdfc0,	0x16790),
		File664("23.ARX",	0xbd40,	0x167ac),
		File2328("00.ARX",	0x3721c0,	0x8c35),
		File2329("01.ARX",	0x25afc0,	0x931a),
		File2330("02.ARX",	0x3d28c0,	0x97d0),
		File2331("03.ARX",	0x2c3740,	0x9f76),
		File2332("04.ARX",	0x32fb00,	0xa4fd),
		File2333("05.ARX",	0x417b80,	0xab5d),
		File2334("06.ARX",	0x22f240,	0xb38d),
		File2335("07.ARX",	0x257200,	0xb7ec),
		File2336("08.ARX",	0x48b580,	0xbc9b),
		File2337("09.ARX",	0x365100,	0xc5b2),
		File2338("10.ARX",	0x3a6bc0,	0xcc7d),
		File2339("11.ARX",	0x4432c0,	0xd3cb),
		File2340("12.ARX",	0x12cb80,	0xdc52),
		File2341("13.ARX",	0xa14c0,	0xdeac),
		File2342("14.ARX",	0xa4cc0,	0xdfef),
		File2343("15.ARX",	0x68580,	0xe139),
		File2344("16.ARX",	0xe1f80,	0xe20a),
		File2345("17.ARX",	0x131380,	0xe3ce),
		File2346("18.ARX",	0x11b800,	0xe631),
		File2347("19.ARX",	0x8a1c0,	0xe868),
		File2348("20.ARX",	0x14ec80,	0xe97d),
		File2349("21.ARX",	0x15b040,	0xec1b),
		File2350("22.ARX",	0x194580,	0xeed2),
		File2351("23.ARX",	0x129300,	0xf1fb),
		File2352("24.ARX",	0x16bb40,	0xf44e),
		File2353("ACT_00.BIN",	0xd833a,	0xf726),
		File2354("ACT_01.BIN",	0xccf7c,	0xf8d7),
		File2355("ACT_02.BIN",	0xe5c52,	0xfa71),
		File2356("ACT_03.BIN",	0xf4cf0,	0xfc3d),
		File2357("ACT_04.BIN",	0x11687e,	0xfe27),
		File2358("ACT_05.BIN",	0xd84c2,	0x10055),
		File2359("ACT_06.BIN",	0xd9706,	0x10206),
		File2360("ACT_07.BIN",	0xdef42,	0x103b9),
		File2361("ACT_08.BIN",	0xd2942,	0x10577),
		File2362("ACT_09.BIN",	0xefbc6,	0x1071d),
		File2363("ACT_10.BIN",	0xda466,	0x108fd),
		File2364("ACT_11.BIN",	0xafdc6,	0x10ab2),
		File2365("ACT_12.BIN",	0x643e8,	0x10c12),
		File2366("ACT_13.BIN",	0x5f528,	0x10cdb),
		File2367("ACT_14.BIN",	0x6340c,	0x10d9a),
		File2368("ACT_15.BIN",	0x58208,	0x10e61),
		File2369("ACT_16.BIN",	0x65816,	0x10f12),
		File2370("ACT_17.BIN",	0x63c82,	0x10fde),
		File2371("ACT_18.BIN",	0x5e164,	0x110a6),
		File2372("ACT_19.BIN",	0x614b4,	0x11163),
		File2373("ACT_20.BIN",	0x89a6e,	0x11226),
		File2374("ACT_21.BIN",	0x61abc,	0x1133a),
		File2375("ACT_22.BIN",	0x607fe,	0x113fe),
		File2376("ACT_23.BIN",	0x7bddc,	0x114bf),
		File2377("ACT_24.BIN",	0x71d8e,	0x115b7),
		File2378("BMP00.PAL",	0x3000,	0x1169b),
		File2379("BMP00.TBL",	0x1e24,	0x116a1),
		File2380("BMP01.PAL",	0x2400,	0x116a5),
		File2381("BMP01.TBL",	0x1484,	0x116aa),
		File2382("BMP02.PAL",	0x2000,	0x116ad),
		File2383("BMP02.TBL",	0x2584,	0x116b1),
		File2384("BMP03.PAL",	0x4400,	0x116b6),
		File2385("BMP03.TBL",	0x19d4,	0x116bf),
		File2386("BMP04.PAL",	0x2400,	0x116c3),
		File2387("BMP04.TBL",	0x1824,	0x116c8),
		File2388("BMP05.PAL",	0x2c00,	0x116cc),
		File2389("BMP05.TBL",	0x21a4,	0x116d2),
		File2390("BMP06.PAL",	0x2800,	0x116d7),
		File2391("BMP06.TBL",	0x15c4,	0x116dc),
		File2392("BMP07.PAL",	0x2400,	0x116df),
		File2393("BMP07.TBL",	0x1db4,	0x116e4),
		File2394("BMP08.PAL",	0x2800,	0x116e8),
		File2395("BMP08.TBL",	0x1dd4,	0x116ed),
		File2396("BMP09.PAL",	0x3000,	0x116f1),
		File2397("BMP09.TBL",	0x1884,	0x116f7),
		File2398("BMP10.PAL",	0x3000,	0x116fb),
		File2399("BMP10.TBL",	0x1bf4,	0x11701),
		File2400("BMP11.PAL",	0x1400,	0x11705),
		File2401("BMP11.TBL",	0x10d4,	0x11708),
		File2402("BMP12.PAL",	0x4c00,	0x1170b),
		File2403("BMP12.TBL",	0x1554,	0x11715),
		File2404("BMP13.PAL",	0x1400,	0x11718),
		File2405("BMP13.TBL",	0x584,	0x1171b),
		File2406("BMP14.PAL",	0x1400,	0x1171c),
		File2407("BMP14.TBL",	0x384,	0x1171f),
		File2408("BMP15.PAL",	0x1000,	0x11720),
		File2409("BMP15.TBL",	0x274,	0x11722),
		File2410("BMP16.PAL",	0xc00,	0x11723),
		File2411("BMP16.TBL",	0x9c4,	0x11725),
		File2412("BMP17.PAL",	0x1400,	0x11727),
		File2413("BMP17.TBL",	0x554,	0x1172a),
		File2414("BMP18.PAL",	0x1400,	0x1172b),
		File2415("BMP18.TBL",	0x5f4,	0x1172e),
		File2416("BMP19.PAL",	0x1000,	0x1172f),
		File2417("BMP19.TBL",	0x494,	0x11731),
		File2418("BMP20.PAL",	0x1400,	0x11732),
		File2419("BMP20.TBL",	0x13d4,	0x11735),
		File2420("BMP21.PAL",	0x1400,	0x11738),
		File2421("BMP21.TBL",	0x654,	0x1173b),
		File2422("BMP22.PAL",	0xc00,	0x1173c),
		File2423("BMP22.TBL",	0x474,	0x1173e),
		File2424("BMP23.PAL",	0x1000,	0x1173f),
		File2425("BMP23.TBL",	0x744,	0x11741),
		File2426("BMP24.PAL",	0x1800,	0x11742),
		File2427("BMP24.TBL",	0x8a4,	0x11745),
		File2428("00.ARX",	0x3718c0,	0x146),
		File2429("01.ARX",	0x25a440,	0x82a),
		File2430("02.ARX",	0x3d1d00,	0xcdf),
		File2431("03.ARX",	0x2c2ac0,	0x1483),
		File2432("04.ARX",	0x32d5c0,	0x1a09),
		File2433("05.ARX",	0x416b80,	0x2064),
		File2434("06.ARX",	0x22e740,	0x2892),
		File2435("07.ARX",	0x257cc0,	0x2cef),
		File2436("08.ARX",	0x48a9c0,	0x319f),
		File2437("09.ARX",	0x3644c0,	0x3ab5),
		File2438("10.ARX",	0x3a7740,	0x417e),
		File2439("11.ARX",	0x4432c0,	0x48cd),
		File2440("12.ARX",	0x12cb80,	0x5154),
		File2441("13.ARX",	0xa14c0,	0x53ae),
		File2442("14.ARX",	0xa4cc0,	0x54f1),
		File2443("15.ARX",	0x68580,	0x563b),
		File2444("16.ARX",	0xe1f80,	0x570c),
		File2445("17.ARX",	0x131380,	0x58d0),
		File2446("18.ARX",	0x11b800,	0x5b33),
		File2447("19.ARX",	0x8a1c0,	0x5d6a),
		File2448("20.ARX",	0x14ec80,	0x5e7f),
		File2449("21.ARX",	0x15b040,	0x611d),
		File2450("22.ARX",	0x194580,	0x63d4),
		File2451("23.ARX",	0x129300,	0x66fd),
		File2452("24.ARX",	0x16bb40,	0x6950),
		File2453("ACT_00.BIN",	0xd8284,	0x6c28),
		File2454("ACT_01.BIN",	0xcc8ca,	0x6dd9),
		File2455("ACT_02.BIN",	0xe5a7a,	0x6f73),
		File2456("ACT_03.BIN",	0xf42e4,	0x713f),
		File2457("ACT_04.BIN",	0x1131de,	0x7328),
		File2458("ACT_05.BIN",	0xd85d4,	0x754f),
		File2459("ACT_06.BIN",	0xdef80,	0x7700),
		File2460("ACT_07.BIN",	0xdca7a,	0x78be),
		File2461("ACT_08.BIN",	0xd3004,	0x7a78),
		File2462("ACT_09.BIN",	0xefc48,	0x7c1f),
		File2463("ACT_10.BIN",	0xd8dce,	0x7dff),
		File2464("ACT_11.BIN",	0xafede,	0x7fb1),
		File2465("ACT_12.BIN",	0x643e8,	0x8111),
		File2466("ACT_13.BIN",	0x5f528,	0x81da),
		File2467("ACT_14.BIN",	0x63428,	0x8299),
		File2468("ACT_15.BIN",	0x58208,	0x8360),
		File2469("ACT_16.BIN",	0x65816,	0x8411),
		File2470("ACT_17.BIN",	0x63c82,	0x84dd),
		File2471("ACT_18.BIN",	0x5e164,	0x85a5),
		File2472("ACT_19.BIN",	0x614b4,	0x8662),
		File2473("ACT_20.BIN",	0x89a6e,	0x8725),
		File2474("ACT_21.BIN",	0x61abc,	0x8839),
		File2475("ACT_22.BIN",	0x607fe,	0x88fd),
		File2476("ACT_23.BIN",	0x7bddc,	0x89be),
		File2477("ACT_24.BIN",	0x71d8e,	0x8ab6),
		File2478("BMP00.PAL",	0x2400,	0x8b9a),
		File2479("BMP00.TBL",	0x1df4,	0x8b9f),
		File2480("BMP01.PAL",	0x1800,	0x8ba3),
		File2481("BMP01.TBL",	0x1454,	0x8ba6),
		File2482("BMP02.PAL",	0x1400,	0x8ba9),
		File2483("BMP02.TBL",	0x2554,	0x8bac),
		File2484("BMP03.PAL",	0x3800,	0x8bb1),
		File2485("BMP03.TBL",	0x19a4,	0x8bb8),
		File2486("BMP04.PAL",	0x1800,	0x8bbc),
		File2487("BMP04.TBL",	0x17f4,	0x8bbf),
		File2488("BMP05.PAL",	0x2000,	0x8bc2),
		File2489("BMP05.TBL",	0x2174,	0x8bc6),
		File2490("BMP06.PAL",	0x1c00,	0x8bcb),
		File2491("BMP06.TBL",	0x1594,	0x8bcf),
		File2492("BMP07.PAL",	0x1800,	0x8bd2),
		File2493("BMP07.TBL",	0x1d84,	0x8bd5),
		File2494("BMP08.PAL",	0x1c00,	0x8bd9),
		File2495("BMP08.TBL",	0x1da4,	0x8bdd),
		File2496("BMP09.PAL",	0x2400,	0x8be1),
		File2497("BMP09.TBL",	0x1854,	0x8be6),
		File2498("BMP10.PAL",	0x2400,	0x8bea),
		File2499("BMP10.TBL",	0x1bc4,	0x8bef),
		File2500("BMP11.PAL",	0x1400,	0x8bf3),
		File2501("BMP11.TBL",	0x10d4,	0x8bf6),
		File2502("BMP12.PAL",	0x4c00,	0x8bf9),
		File2503("BMP12.TBL",	0x1554,	0x8c03),
		File2504("BMP13.PAL",	0x1400,	0x8c06),
		File2505("BMP13.TBL",	0x584,	0x8c09),
		File2506("BMP14.PAL",	0x1400,	0x8c0a),
		File2507("BMP14.TBL",	0x384,	0x8c0d),
		File2508("BMP15.PAL",	0x1000,	0x8c0e),
		File2509("BMP15.TBL",	0x274,	0x8c10),
		File2510("BMP16.PAL",	0xc00,	0x8c11),
		File2511("BMP16.TBL",	0x9c4,	0x8c13),
		File2512("BMP17.PAL",	0x1400,	0x8c15),
		File2513("BMP17.TBL",	0x554,	0x8c18),
		File2514("BMP18.PAL",	0x1400,	0x8c19),
		File2515("BMP18.TBL",	0x5f4,	0x8c1c),
		File2516("BMP19.PAL",	0x1000,	0x8c1d),
		File2517("BMP19.TBL",	0x494,	0x8c1f),
		File2518("BMP20.PAL",	0x1400,	0x8c20),
		File2519("BMP20.TBL",	0x13d4,	0x8c23),
		File2520("BMP21.PAL",	0x1400,	0x8c26),
		File2521("BMP21.TBL",	0x654,	0x8c29),
		File2522("BMP22.PAL",	0xc00,	0x8c2a),
		File2523("BMP22.TBL",	0x474,	0x8c2c),
		File2524("BMP23.PAL",	0x1000,	0x8c2d),
		File2525("BMP23.TBL",	0x744,	0x8c2f),
		File2526("BMP24.PAL",	0x1800,	0x8c30),
		File2527("BMP24.TBL",	0x8a4,	0x8c33);

		private int offset;
		private int size;
		private String filename;

		ArcanaFiles(String s,int size,int offset)
		{
			this.filename = s;
			this.offset = offset;
			this.size = size;
		}
		public int getOffset()
		{
			return this.offset;
		}
		public int getSize()
		{
			return this.size;
		}
		public String getFilename()
		{
			return filename;
		}
	}
	public void setFile(File f)
	{
		try {
			assets.iso = new RandomAccessFile(f,"r");
		} catch (FileNotFoundException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	public static Loader getInstance()
	{
		if(assets==null)
			assets = new Loader();
		return assets;
	}
	public static void removeInstance()
	{
		assets = null;
	}
	ByteBuffer getFile(int filenum)
	{
		int offset = ArcanaFiles.values()[filenum].getOffset()*compression+ cvmStart + dataStart;
		int size = ArcanaFiles.values()[filenum].getSize();
		byte[] file = new byte[size];
		try {
			iso.seek(offset);
			iso.read(file);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return ByteBuffer.wrap(file);
	}
	String getFileName(int filenum)
	{
		return ArcanaFiles.values()[filenum].getFilename();
	}
	JFileChooser chooser = new JFileChooser();
	final FileNameExtensionFilter isoFilter = new FileNameExtensionFilter(
            "Arcana Heart ISO", "iso");
	public void showDialog(Component parent)
	{
		chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
		chooser.setFileFilter(isoFilter);
        int returnVal = chooser.showOpenDialog(parent);
        if(returnVal == JFileChooser.APPROVE_OPTION) {
        	assets.setFile(chooser.getSelectedFile());
        	if(!loaded)
        		initMenu();
    		//Now we can load the character.
        	loaded=true;
        }
	}
	public ArrayList<Animation> getAnimations(final Character character)
	{
		anims = new ActFile(character);
		return anims.getAnimations();
	}
	public void setPalette(int n)
	{
		anims.setPalette(n);
	}
	public int getMaxPalettes()
	{
		return anims.getMaxPalettes();
	}
	public Character[] getCharacters()
	{
		if(loaded)
			return Loader.Characters.values();
		return new Character[0];
	}
	public static void main(String args[])throws IOException
	{
		Loader a = Loader.getInstance();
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
		a.setFile(new File(filename));
		//Character c = Loader.Characters.MILDRED;
		for(int n = 0;n < 23;n++)
		{
			byte[] data = a.getFile(n+62).array();
			FileOutputStream fos = new FileOutputStream(new File(a.getFileName(n+62)));
			System.out.println(a.getFileName(n+62));
			fos.write(data);
			fos.close();
		}
		
	}
	public void addMenu(JMenuBar menubar)
	{
		menubar.add(boxes);
	}
	public void initMenu() {
		boxes = new JMenu("Show Boxes");
		JMenuItem push = new JMenuItem("Push Box");
		JMenuItem hitbox = new JMenuItem("Collision Boxes");
		JMenuItem attack = new JMenuItem("Attack Boxes");
		JMenuItem clash = new JMenuItem("Clash Boxes");
		JMenuItem proj = new JMenuItem("Projectile Deflect Boxes");
		JMenuItem misc = new JMenuItem("Miscellaneous Boxes");
		
		push.addActionListener(this);
		hitbox.addActionListener(this);
		attack.addActionListener(this);
		clash.addActionListener(this);
		proj.addActionListener(this);
		misc.addActionListener(this);
		
		boxes.add(push);
		boxes.add(hitbox);
		boxes.add(attack);
		boxes.add(clash);
		boxes.add(proj);
		boxes.add(misc);
		
		flags = new boolean[6];
		for(int n = 0;n < 6;n++)
		{
			flags[n] = true;
		}
	}
	public void removeMenu(JMenuBar menubar)
	{
		menubar.remove(boxes);
	}
	@Override
	public void actionPerformed(ActionEvent arg0) {
		String command = arg0.getActionCommand();
		if(command.equals("Push Box"))
		{
			flags[0] = !flags[0];
		}
		else if(command.equals("Collision Boxes"))
		{
			flags[1] = !flags[1];
		}
		else if(command.equals("Attack Boxes"))
		{
			flags[2] = !flags[2];
		}
		else if(command.equals("Clash Boxes"))
		{
			flags[3] = !flags[3];
		}
		else if(command.equals("Projectile Deflect Boxes"))
		{
			flags[4] = !flags[4];
		}
		else if(command.equals("Miscellaneous Boxes"))
		{
			flags[5] = !flags[5];
		}
	}
}
