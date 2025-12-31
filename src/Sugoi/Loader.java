package Sugoi;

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

import Arcana.ActFile;
import GUI.FrameViewer;
import Generic.Animation;
import Generic.Character;
import Generic.Loadable;

public class Loader extends Loadable implements ActionListener {
	final int cvmStart = 0xdc800;
	final int dataStart = 0x1800;
	final int compression = 0x800;
	RandomAccessFile iso;
	boolean loaded = false;
	ActFileSugoi anims;
	static Loader assets;
	JMenu boxes;
	
	public enum Characters implements Character {
		HEART		("Heart Aino",new int[]{25,0,23,24}),
		SAKI		("Saki Tsuzura",new int[]{37,1,35,36}),
		KAMUI		("Kamui Tokinomiya",new int[]{49,2,47,48}),
		KONOHA		("Konoha",new int[]{61,3,59,60}),
		MAORI		("Maori Kasuga",new int[]{73,4,71,72}),
		MEIFANG		("Mei-Fang",new int[]{85,5,83,84}),
		LILICA		("Lilica Felchenerow",new int[]{97,6,95,96}),
		LIESELOTTE	("Lieselotte Achenbach",new int[]{109,7,107,108}),
		YORIKO		("Yoriko Yasuzumi",new int[]{121,8,119,120}),
		KIRA		("Kira Daidohji",new int[]{133,9,131,132}),
		FIONA		("Fiona Mayfield",new int[]{145,10,143,144}),
		MILDRED		("Mildred Avallone",new int[]{157,11,155,156}),
		PETRA		("Petra Johanna Lagerkvist",new int[]{169,12,167,168}),
		ZENIA		("Zenia Valov",new int[]{181,13,179,180}),
		ANGELIA		("Angelia Avallone",new int[]{193,14,191,192}),
		ELSA		("Elsa La Conti",new int[]{205,15,203,204}),
		CLARICE		("Clarice Di Lanza",new int[]{217,16,215,216}),
		CATHERINE	("Catherine Kyobashi",new int[]{229,17,227,228}),
		DOROTHY		("Dorothy Albright",new int[]{241,18,239,240}),
		ANGELIAB	("Angelia Avallone (Boss)",new int[]{253,19,251,252}),
		AKANE		("Akane Inukawa",new int[]{265,20,263,264}),
		NAZUNA		("Nazuna Inukawa",new int[]{277,21,275,276}),
		PARACE		("Parace L'Sia",new int[]{289,22,287,288}),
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
		METAL		("Metal - Oreichalkos",new int[]{108,133,181,182});

		Loader assets = Loader.getInstance();
	    private final int[] offsets;
	    private String name;
	    private boolean hasExtra = false;
	    private int extraoffset=465;
	    Characters(String name,int[] offsets) {
	        this.offsets = offsets;
	        this.name = name;
	        this.hasExtra = true;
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
			return assets.getFile(extraoffset+2);
		}
		@Override
		public ByteBuffer getPaletteFile2() {
			return assets.getFile(extraoffset);
		}
		@Override
		public ByteBuffer getSpriteTable2() {
			return assets.getFile(extraoffset+1);
		}
		@Override
		public boolean hasExtra() {
			return hasExtra;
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
		File706("ACT_00.AC6",	0x1628fa,	0x4f),
		File707("ACT_01.AC6",	0x16ce28,	0x315),
		File708("ACT_02.AC6",	0x190d54,	0x5ef),
		File709("ACT_03.AC6",	0x198ece,	0x911),
		File710("ACT_04.AC6",	0x1ef8d0,	0xc43),
		File711("ACT_05.AC6",	0x19025c,	0x1023),
		File712("ACT_06.AC6",	0x1969cc,	0x1344),
		File713("ACT_07.AC6",	0x175b88,	0x1672),
		File714("ACT_08.AC6",	0x1705c8,	0x195e),
		File715("ACT_09.AC6",	0x18bcd8,	0x1c3f),
		File716("ACT_10.AC6",	0x17acb6,	0x1f57),
		File717("ACT_11.AC6",	0xf54ae,	0x224d),
		File718("ACT_12.AC6",	0x19ae1a,	0x2438),
		File719("ACT_13.AC6",	0x18d0f8,	0x276e),
		File720("ACT_14.AC6",	0x1bfc68,	0x2a89),
		File721("ACT_15.AC6",	0x171d98,	0x2e09),
		File722("ACT_16.AC6",	0x193508,	0x30ed),
		File723("ACT_17.AC6",	0x19bd88,	0x3414),
		File724("ACT_18.AC6",	0x1cd75c,	0x374c),
		File725("ACT_19.AC6",	0x1c5b3a,	0x3ae7),
		File726("ACT_20.AC6",	0x1a6308,	0x3e73),
		File727("ACT_21.AC6",	0x1bfd6a,	0x41c0),
		File728("ACT_22.AC6",	0x1937d4,	0x4540),
		File729("CHARA_00.PAL",	0x3800,	0x4867),
		File730("CHARA_00.TBL",	0x23d4,	0x486e),
		File731("CHARA_00_0.ARX",	0x2fc980,	0x4873),
		File732("CHARA_00_1.ARX",	0x2fc980,	0x4e6d),
		File733("CHARA_00_2.ARX",	0x2fc940,	0x5467),
		File734("CHARA_00_3.ARX",	0x2fc940,	0x5a61),
		File735("CHARA_00_4.ARX",	0x2fc840,	0x605b),
		File736("CHARA_00_5.ARX",	0x2fc980,	0x6655),
		File737("CHARA_00_6.ARX",	0x2fc900,	0x6c4f),
		File738("CHARA_00_7.ARX",	0x2fc980,	0x7249),
		File739("CHARA_00_8.ARX",	0x2fc980,	0x7843),
		File740("CHARA_00_9.ARX",	0x2fc980,	0x7e3d),
		File741("CHARA_01.PAL",	0x3000,	0x8437),
		File742("CHARA_01.TBL",	0x1d64,	0x843d),
		File743("CHARA_01_0.ARX",	0x2f7a40,	0x8441),
		File744("CHARA_01_1.ARX",	0x2f79c0,	0x8a31),
		File745("CHARA_01_2.ARX",	0x2f7a40,	0x9021),
		File746("CHARA_01_3.ARX",	0x2f7a80,	0x9611),
		File747("CHARA_01_4.ARX",	0x2f7a80,	0x9c01),
		File748("CHARA_01_5.ARX",	0x2f7a80,	0xa1f1),
		File749("CHARA_01_6.ARX",	0x2f7a40,	0xa7e1),
		File750("CHARA_01_7.ARX",	0x2f78c0,	0xadd1),
		File751("CHARA_01_8.ARX",	0x2f7a80,	0xb3c1),
		File752("CHARA_01_9.ARX",	0x2f7a40,	0xb9b1),
		File753("CHARA_02.PAL",	0x3400,	0xbfa1),
		File754("CHARA_02.TBL",	0x37b4,	0xbfa8),
		File755("CHARA_02_0.ARX",	0x2e22c0,	0xbfaf),
		File756("CHARA_02_1.ARX",	0x2e22c0,	0xc574),
		File757("CHARA_02_2.ARX",	0x2e2300,	0xcb39),
		File758("CHARA_02_3.ARX",	0x2e2340,	0xd0fe),
		File759("CHARA_02_4.ARX",	0x2e2300,	0xd6c3),
		File760("CHARA_02_5.ARX",	0x2e2300,	0xdc88),
		File761("CHARA_02_6.ARX",	0x2e2300,	0xe24d),
		File762("CHARA_02_7.ARX",	0x2e22c0,	0xe812),
		File763("CHARA_02_8.ARX",	0x2e2200,	0xedd7),
		File764("CHARA_02_9.ARX",	0x2e2340,	0xf39c),
		File765("CHARA_03.PAL",	0x9000,	0xf961),
		File766("CHARA_03.TBL",	0x2224,	0xf973),
		File767("CHARA_03_0.ARX",	0x2dfc80,	0xf978),
		File768("CHARA_03_1.ARX",	0x2dfc80,	0xff38),
		File769("CHARA_03_2.ARX",	0x2dfc00,	0x104f8),
		File770("CHARA_03_3.ARX",	0x2dfc40,	0x10ab8),
		File771("CHARA_03_4.ARX",	0x2dfc80,	0x11078),
		File772("CHARA_03_5.ARX",	0x2dfc80,	0x11638),
		File773("CHARA_03_6.ARX",	0x2dfc80,	0x11bf8),
		File774("CHARA_03_7.ARX",	0x2dfc80,	0x121b8),
		File775("CHARA_03_8.ARX",	0x2dfc40,	0x12778),
		File776("CHARA_03_9.ARX",	0x2dfb00,	0x12d38),
		File777("CHARA_04.PAL",	0x3c00,	0x132f8),
		File778("CHARA_04.TBL",	0x27a4,	0x13300),
		File779("CHARA_04_0.ARX",	0x2d3780,	0x13305),
		File780("CHARA_04_1.ARX",	0x2d37c0,	0x138ac),
		File781("CHARA_04_2.ARX",	0x2d3780,	0x13e53),
		File782("CHARA_04_3.ARX",	0x2d37c0,	0x143fa),
		File783("CHARA_04_4.ARX",	0x2d38c0,	0x149a1),
		File784("CHARA_04_5.ARX",	0x2d3840,	0x14f49),
		File785("CHARA_04_6.ARX",	0x2d3840,	0x154f1),
		File786("CHARA_04_7.ARX",	0x2d3800,	0x15a99),
		File787("CHARA_04_8.ARX",	0x2d3780,	0x16040),
		File788("CHARA_04_9.ARX",	0x2d3680,	0x165e7),
		File789("CHARA_05.PAL",	0x5400,	0x16b8e),
		File790("CHARA_05.TBL",	0x2914,	0x16b99),
		File791("CHARA_05_0.ARX",	0x2d4e40,	0x16b9f),
		File792("CHARA_05_1.ARX",	0x2d4e40,	0x17149),
		File793("CHARA_05_2.ARX",	0x2d4e40,	0x176f3),
		File794("CHARA_05_3.ARX",	0x2d4e40,	0x17c9d),
		File795("CHARA_05_4.ARX",	0x2d4e40,	0x18247),
		File796("CHARA_05_5.ARX",	0x2d4dc0,	0x187f1),
		File797("CHARA_05_6.ARX",	0x2d4e40,	0x18d9b),
		File798("CHARA_05_7.ARX",	0x2d4e00,	0x19345),
		File799("CHARA_05_8.ARX",	0x2d4e40,	0x198ef),
		File800("CHARA_05_9.ARX",	0x2d4e40,	0x19e99),
		File801("CHARA_06.PAL",	0x4400,	0x1a443),
		File802("CHARA_06.TBL",	0x2694,	0x1a44c),
		File803("CHARA_06_0.ARX",	0x2dc800,	0x1a451),
		File804("CHARA_06_1.ARX",	0x2dc800,	0x1aa0a),
		File805("CHARA_06_2.ARX",	0x2dc7c0,	0x1afc3),
		File806("CHARA_06_3.ARX",	0x2dc800,	0x1b57c),
		File807("CHARA_06_4.ARX",	0x2dc800,	0x1bb35),
		File808("CHARA_06_5.ARX",	0x2dc780,	0x1c0ee),
		File809("CHARA_06_6.ARX",	0x2dc800,	0x1c6a7),
		File810("CHARA_06_7.ARX",	0x2dc780,	0x1cc60),
		File811("CHARA_06_8.ARX",	0x2dc800,	0x1d219),
		File812("CHARA_06_9.ARX",	0x2dc800,	0x1d7d2),
		File813("CHARA_07.PAL",	0x3800,	0x1dd8b),
		File814("CHARA_07.TBL",	0x2374,	0x1dd92),
		File815("CHARA_07_0.ARX",	0x298300,	0x1dd97),
		File816("CHARA_07_1.ARX",	0x298300,	0x1e2c8),
		File817("CHARA_07_2.ARX",	0x298300,	0x1e7f9),
		File818("CHARA_07_3.ARX",	0x298300,	0x1ed2a),
		File819("CHARA_07_4.ARX",	0x298300,	0x1f25b),
		File820("CHARA_07_5.ARX",	0x298300,	0x1f78c),
		File821("CHARA_07_6.ARX",	0x298280,	0x1fcbd),
		File822("CHARA_07_7.ARX",	0x298300,	0x201ee),
		File823("CHARA_07_8.ARX",	0x298300,	0x2071f),
		File824("CHARA_07_9.ARX",	0x298300,	0x20c50),
		File825("CHARA_08.PAL",	0x4800,	0x21181),
		File826("CHARA_08.TBL",	0x24c4,	0x2118a),
		File827("CHARA_08_0.ARX",	0x2e0f00,	0x2118f),
		File828("CHARA_08_1.ARX",	0x2e0ec0,	0x21751),
		File829("CHARA_08_2.ARX",	0x2e0d80,	0x21d13),
		File830("CHARA_08_3.ARX",	0x2e0e00,	0x222d5),
		File831("CHARA_08_4.ARX",	0x2e0e00,	0x22897),
		File832("CHARA_08_5.ARX",	0x2e0f40,	0x22e59),
		File833("CHARA_08_6.ARX",	0x2e0e00,	0x2341b),
		File834("CHARA_08_7.ARX",	0x2e0e00,	0x239dd),
		File835("CHARA_08_8.ARX",	0x2e0f00,	0x23f9f),
		File836("CHARA_08_9.ARX",	0x2e0e80,	0x24561),
		File837("CHARA_09.PAL",	0x4000,	0x24b23),
		File838("CHARA_09.TBL",	0x1ef4,	0x24b2b),
		File839("CHARA_09_0.ARX",	0x2d0680,	0x24b2f),
		File840("CHARA_09_1.ARX",	0x2d06c0,	0x250d0),
		File841("CHARA_09_2.ARX",	0x2d0440,	0x25671),
		File842("CHARA_09_3.ARX",	0x2d0700,	0x25c12),
		File843("CHARA_09_4.ARX",	0x2d0600,	0x261b3),
		File844("CHARA_09_5.ARX",	0x2d0640,	0x26754),
		File845("CHARA_09_6.ARX",	0x2d0540,	0x26cf5),
		File846("CHARA_09_7.ARX",	0x2d04c0,	0x27296),
		File847("CHARA_09_8.ARX",	0x2d0600,	0x27837),
		File848("CHARA_09_9.ARX",	0x2d0640,	0x27dd8),
		File849("CHARA_10.PAL",	0x4800,	0x28379),
		File850("CHARA_10.TBL",	0x2784,	0x28382),
		File851("CHARA_10_0.ARX",	0x2d6300,	0x28387),
		File852("CHARA_10_1.ARX",	0x2d6300,	0x28934),
		File853("CHARA_10_2.ARX",	0x2d6280,	0x28ee1),
		File854("CHARA_10_3.ARX",	0x2d6300,	0x2948e),
		File855("CHARA_10_4.ARX",	0x2d6300,	0x29a3b),
		File856("CHARA_10_5.ARX",	0x2d62c0,	0x29fe8),
		File857("CHARA_10_6.ARX",	0x2d6300,	0x2a595),
		File858("CHARA_10_7.ARX",	0x2d6200,	0x2ab42),
		File859("CHARA_10_8.ARX",	0x2d6300,	0x2b0ef),
		File860("CHARA_10_9.ARX",	0x2d61c0,	0x2b69c),
		File861("CHARA_11.PAL",	0x1400,	0x2bc49),
		File862("CHARA_11.TBL",	0xeb4,	0x2bc4c),
		File863("CHARA_11_0.ARX",	0x2215c0,	0x2bc4e),
		File864("CHARA_11_1.ARX",	0x2214c0,	0x2c091),
		File865("CHARA_11_2.ARX",	0x221480,	0x2c4d4),
		File866("CHARA_11_3.ARX",	0x221580,	0x2c917),
		File867("CHARA_11_4.ARX",	0x2214c0,	0x2cd5a),
		File868("CHARA_11_5.ARX",	0x220d40,	0x2d19d),
		File869("CHARA_11_6.ARX",	0x221dc0,	0x2d5df),
		File870("CHARA_11_7.ARX",	0x221e40,	0x2da23),
		File871("CHARA_11_8.ARX",	0x121dc0,	0x2de67),
		File872("CHARA_11_9.ARX",	0x121e00,	0x2e0ab),
		File873("CHARA_12.PAL",	0x4000,	0x2e2ef),
		File874("CHARA_12.TBL",	0x3e34,	0x2e2f7),
		File875("CHARA_12_0.ARX",	0x2ea3c0,	0x2e2ff),
		File876("CHARA_12_1.ARX",	0x2ea340,	0x2e8d4),
		File877("CHARA_12_2.ARX",	0x2ea440,	0x2eea9),
		File878("CHARA_12_3.ARX",	0x2ea4c0,	0x2f47e),
		File879("CHARA_12_4.ARX",	0x2ea340,	0x2fa53),
		File880("CHARA_12_5.ARX",	0x2ea400,	0x30028),
		File881("CHARA_12_6.ARX",	0x2ea4c0,	0x305fd),
		File882("CHARA_12_7.ARX",	0x2ea400,	0x30bd2),
		File883("CHARA_12_8.ARX",	0x2ea440,	0x311a7),
		File884("CHARA_12_9.ARX",	0x2ea480,	0x3177c),
		File885("CHARA_13.PAL",	0xc000,	0x31d51),
		File886("CHARA_13.TBL",	0x2d74,	0x31d69),
		File887("CHARA_13_0.ARX",	0x2e6080,	0x31d6f),
		File888("CHARA_13_1.ARX",	0x2e6040,	0x3233c),
		File889("CHARA_13_2.ARX",	0x2e6180,	0x32909),
		File890("CHARA_13_3.ARX",	0x2e6280,	0x32ed6),
		File891("CHARA_13_4.ARX",	0x2e60c0,	0x334a3),
		File892("CHARA_13_5.ARX",	0x2e6200,	0x33a70),
		File893("CHARA_13_6.ARX",	0x2e61c0,	0x3403d),
		File894("CHARA_13_7.ARX",	0x2e5e00,	0x3460a),
		File895("CHARA_13_8.ARX",	0x2e6180,	0x34bd6),
		File896("CHARA_13_9.ARX",	0x2e6100,	0x351a3),
		File897("CHARA_14.PAL",	0x6000,	0x35770),
		File898("CHARA_14.TBL",	0x3044,	0x3577c),
		File899("CHARA_14_0.ARX",	0x2dbb00,	0x35783),
		File900("CHARA_14_1.ARX",	0x2dbac0,	0x35d3b),
		File901("CHARA_14_2.ARX",	0x2dba80,	0x362f3),
		File902("CHARA_14_3.ARX",	0x2dba40,	0x368ab),
		File903("CHARA_14_4.ARX",	0x2db9c0,	0x36e63),
		File904("CHARA_14_5.ARX",	0x2dbac0,	0x3741b),
		File905("CHARA_14_6.ARX",	0x2dbb00,	0x379d3),
		File906("CHARA_14_7.ARX",	0x2dbac0,	0x37f8b),
		File907("CHARA_14_8.ARX",	0x2dba40,	0x38543),
		File908("CHARA_14_9.ARX",	0x2dbac0,	0x38afb),
		File909("CHARA_15.PAL",	0x4400,	0x390b3),
		File910("CHARA_15.TBL",	0x2dc4,	0x390bc),
		File911("CHARA_15_0.ARX",	0x2cd240,	0x390c2),
		File912("CHARA_15_1.ARX",	0x2cd240,	0x3965d),
		File913("CHARA_15_2.ARX",	0x2cd1c0,	0x39bf8),
		File914("CHARA_15_3.ARX",	0x2cd200,	0x3a193),
		File915("CHARA_15_4.ARX",	0x2cd1c0,	0x3a72e),
		File916("CHARA_15_5.ARX",	0x2cd240,	0x3acc9),
		File917("CHARA_15_6.ARX",	0x2cd180,	0x3b264),
		File918("CHARA_15_7.ARX",	0x2cd140,	0x3b7ff),
		File919("CHARA_15_8.ARX",	0x2cd200,	0x3bd9a),
		File920("CHARA_15_9.ARX",	0x2cd240,	0x3c335),
		File921("CHARA_16.PAL",	0x4400,	0x3c8d0),
		File922("CHARA_16.TBL",	0x3844,	0x3c8d9),
		File923("CHARA_16_0.ARX",	0x2f1d80,	0x3c8e1),
		File924("CHARA_16_1.ARX",	0x2f1ac0,	0x3cec5),
		File925("CHARA_16_2.ARX",	0x2f1ac0,	0x3d4a9),
		File926("CHARA_16_3.ARX",	0x2f1d40,	0x3da8d),
		File927("CHARA_16_4.ARX",	0x2f1e40,	0x3e071),
		File928("CHARA_16_5.ARX",	0x2f1b40,	0x3e655),
		File929("CHARA_16_6.ARX",	0x2f1d00,	0x3ec39),
		File930("CHARA_16_7.ARX",	0x2f1ac0,	0x3f21d),
		File931("CHARA_16_8.ARX",	0x2f1d00,	0x3f801),
		File932("CHARA_16_9.ARX",	0x2f1c40,	0x3fde5),
		File933("CHARA_17.PAL",	0x6800,	0x403c9),
		File934("CHARA_17.TBL",	0x1d24,	0x403d6),
		File935("CHARA_17_0.ARX",	0x2ffdc0,	0x403da),
		File936("CHARA_17_1.ARX",	0x2ffd80,	0x409da),
		File937("CHARA_17_2.ARX",	0x2ffd80,	0x40fda),
		File938("CHARA_17_3.ARX",	0x2ffd80,	0x415da),
		File939("CHARA_17_4.ARX",	0x2ffe00,	0x41bda),
		File940("CHARA_17_5.ARX",	0x2ffdc0,	0x421da),
		File941("CHARA_17_6.ARX",	0x2ffdc0,	0x427da),
		File942("CHARA_17_7.ARX",	0x2ffcc0,	0x42dda),
		File943("CHARA_17_8.ARX",	0x2ffe00,	0x433da),
		File944("CHARA_17_9.ARX",	0x2ffd80,	0x439da),
		File945("CHARA_18.PAL",	0x9800,	0x43fda),
		File946("CHARA_18.TBL",	0x3c24,	0x43fed),
		File947("CHARA_18_0.ARX",	0x315680,	0x43ff5),
		File948("CHARA_18_1.ARX",	0x3156c0,	0x44620),
		File949("CHARA_18_2.ARX",	0x3156c0,	0x44c4b),
		File950("CHARA_18_3.ARX",	0x3156c0,	0x45276),
		File951("CHARA_18_4.ARX",	0x3156c0,	0x458a1),
		File952("CHARA_18_5.ARX",	0x3156c0,	0x45ecc),
		File953("CHARA_18_6.ARX",	0x315680,	0x464f7),
		File954("CHARA_18_7.ARX",	0x3156c0,	0x46b22),
		File955("CHARA_18_8.ARX",	0x3156c0,	0x4714d),
		File956("CHARA_18_9.ARX",	0x315680,	0x47778),
		File957("CHARA_19.PAL",	0x4000,	0x47da3),
		File958("CHARA_19.TBL",	0x2fc4,	0x47dab),
		File959("CHARA_19_0.ARX",	0x2d9b40,	0x47db1),
		File960("CHARA_19_1.ARX",	0x2d9bc0,	0x48365),
		File961("CHARA_19_2.ARX",	0x2d9b00,	0x48919),
		File962("CHARA_19_3.ARX",	0x2d9b00,	0x48ecd),
		File963("CHARA_19_4.ARX",	0x2d9b00,	0x49481),
		File964("CHARA_19_5.ARX",	0x2d9b40,	0x49a35),
		File965("CHARA_19_6.ARX",	0x2d9b00,	0x49fe9),
		File966("CHARA_19_7.ARX",	0x2d9bc0,	0x4a59d),
		File967("CHARA_19_8.ARX",	0x2d9bc0,	0x4ab51),
		File968("CHARA_19_9.ARX",	0x2d9bc0,	0x4b105),
		File969("CHARA_20.PAL",	0x4000,	0x4b6b9),
		File970("CHARA_20.TBL",	0x28a4,	0x4b6c1),
		File971("CHARA_20_0.ARX",	0x2da480,	0x4b6c7),
		File972("CHARA_20_1.ARX",	0x2da3c0,	0x4bc7c),
		File973("CHARA_20_2.ARX",	0x2da480,	0x4c231),
		File974("CHARA_20_3.ARX",	0x2da440,	0x4c7e6),
		File975("CHARA_20_4.ARX",	0x2da4c0,	0x4cd9b),
		File976("CHARA_20_5.ARX",	0x2da440,	0x4d350),
		File977("CHARA_20_6.ARX",	0x2da340,	0x4d905),
		File978("CHARA_20_7.ARX",	0x2da4c0,	0x4deba),
		File979("CHARA_20_8.ARX",	0x2da4c0,	0x4e46f),
		File980("CHARA_20_9.ARX",	0x2da4c0,	0x4ea24),
		File981("CHARA_21.PAL",	0x6c00,	0x4efd9),
		File982("CHARA_21.TBL",	0x3be4,	0x4efe7),
		File983("CHARA_21_0.ARX",	0x2e3bc0,	0x4efef),
		File984("CHARA_21_1.ARX",	0x2e3c00,	0x4f5b7),
		File985("CHARA_21_2.ARX",	0x2e3b80,	0x4fb7f),
		File986("CHARA_21_3.ARX",	0x2e3ac0,	0x50147),
		File987("CHARA_21_4.ARX",	0x2e3c00,	0x5070f),
		File988("CHARA_21_5.ARX",	0x2e3c40,	0x50cd7),
		File989("CHARA_21_6.ARX",	0x2e39c0,	0x5129f),
		File990("CHARA_21_7.ARX",	0x2e3580,	0x51867),
		File991("CHARA_21_8.ARX",	0x2e3480,	0x51e2e),
		File992("CHARA_21_9.ARX",	0x2e3bc0,	0x523f5),
		File993("CHARA_22.PAL",	0x4c00,	0x529bd),
		File994("CHARA_22.TBL",	0x2754,	0x529c7),
		File995("CHARA_22_0.ARX",	0x289680,	0x529cc),
		File996("CHARA_22_1.ARX",	0x289680,	0x52edf),
		File997("CHARA_22_2.ARX",	0x289680,	0x533f2),
		File998("CHARA_22_3.ARX",	0x289680,	0x53905),
		File999("CHARA_22_4.ARX",	0x289680,	0x53e18),
		File1000("CHARA_22_5.ARX",	0x289680,	0x5432b),
		File1001("CHARA_22_6.ARX",	0x289640,	0x5483e),
		File1002("CHARA_22_7.ARX",	0x289680,	0x54d51),
		File1003("CHARA_22_8.ARX",	0x289680,	0x55264),
		File1004("CHARA_22_9.ARX",	0x289680,	0x55777),
		File1005("CHARA_99.PAL",	0x1400,	0x55c8a),
		File1006("CHARA_99.TBL",	0x23d4,	0x55c8d),
		File1007("EFFECT_02_00.PAL",	0x3000,	0x55c92),
		File1008("EFFECT_02_00.TBL",	0x194,	0x55c98),
		File1009("EFFECT_02_01.PAL",	0x2800,	0x55c99),
		File1010("EFFECT_02_01.TBL",	0x174,	0x55c9e),
		File1011("EFFECT_02_02.PAL",	0x2c00,	0x55c9f),
		File1012("EFFECT_02_02.TBL",	0x3c4,	0x55ca5),
		File1013("EFFECT_02_03.PAL",	0x3c00,	0x55ca6),
		File1014("EFFECT_02_03.TBL",	0x174,	0x55cae),
		File1015("EFFECT_02_04.PAL",	0x2c00,	0x55caf),
		File1016("EFFECT_02_04.TBL",	0x144,	0x55cb5),
		File1017("EFFECT_02_05.PAL",	0x2c00,	0x55cb6),
		File1018("EFFECT_02_05.TBL",	0x174,	0x55cbc),
		File1019("EFFECT_02_06.PAL",	0x2c00,	0x55cbd),
		File1020("EFFECT_02_06.TBL",	0x194,	0x55cc3),
		File1021("EFFECT_02_07.PAL",	0x2c00,	0x55cc4),
		File1022("EFFECT_02_07.TBL",	0x114,	0x55cca),
		File1023("EFFECT_02_08.PAL",	0x3000,	0x55ccb),
		File1024("EFFECT_02_08.TBL",	0xb4,	0x55cd1),
		File1025("EFFECT_02_09.PAL",	0x2c00,	0x55cd2),
		File1026("EFFECT_02_09.TBL",	0x1a4,	0x55cd8),
		File1027("EFFECT_02_10.PAL",	0x2c00,	0x55cd9),
		File1028("EFFECT_02_10.TBL",	0xb4,	0x55cdf),
		File1029("EFFECT_02_11.PAL",	0x0,	0x55ce0),
		File1030("EFFECT_02_11.TBL",	0x0,	0x55ce0),
		File1031("EFFECT_02_12.PAL",	0x2800,	0x55ce0),
		File1032("EFFECT_02_12.TBL",	0x174,	0x55ce5),
		File1033("EFFECT_02_13.PAL",	0x2c00,	0x55ce6),
		File1034("EFFECT_02_13.TBL",	0xd4,	0x55cec),
		File1035("EFFECT_02_14.PAL",	0x3400,	0x55ced),
		File1036("EFFECT_02_14.TBL",	0x184,	0x55cf4),
		File1037("EFFECT_02_15.PAL",	0x3000,	0x55cf5),
		File1038("EFFECT_02_15.TBL",	0x174,	0x55cfb),
		File1039("EFFECT_02_16.PAL",	0x3000,	0x55cfc),
		File1040("EFFECT_02_16.TBL",	0x94,	0x55d02),
		File1041("EFFECT_02_17.PAL",	0x3400,	0x55d03),
		File1042("EFFECT_02_17.TBL",	0x1f4,	0x55d0a),
		File1043("EFFECT_02_18.PAL",	0x5800,	0x55d0b),
		File1044("EFFECT_02_18.TBL",	0x2d4,	0x55d16),
		File1045("EFFECT_02_19.PAL",	0x0,	0x55d17),
		File1046("EFFECT_02_19.TBL",	0x0,	0x55d17),
		File1047("EFFECT_02_20.PAL",	0x2800,	0x55d17),
		File1048("EFFECT_02_20.TBL",	0x104,	0x55d1c),
		File1049("EFFECT_02_21.PAL",	0x3800,	0x55d1d),
		File1050("EFFECT_02_21.TBL",	0x3c4,	0x55d24),
		File1051("EFFECT_02_22.PAL",	0xc00,	0x55d25),
		File1052("EFFECT_02_22.TBL",	0x114,	0x55d27),
		File1053("ACT_00.AC6",	0xbfe20,	0x55d28),
		File1054("ACT_00.AC6",	0xb21e0,	0x7e982),
		File1055("ACT_01.AC6",	0xb104c,	0x7eae7),
		File1056("ACT_02.AC6",	0xa78a0,	0x7ec4a),
		File1057("ACT_03.AC6",	0xb407c,	0x7ed9a),
		File1058("ACT_04.AC6",	0xafaaa,	0x7ef03),
		File1059("ACT_05.AC6",	0xb82f0,	0x7f063),
		File1060("ACT_06.AC6",	0xb79ce,	0x7f1d4),
		File1061("ACT_07.AC6",	0xe9cc2,	0x7f344),
		File1062("ACT_08.AC6",	0xae550,	0x7f518),
		File1063("ACT_09.AC6",	0xb53c6,	0x7f675),
		File1064("ACT_10.AC6",	0xc6eb0,	0x7f7e0),
		File1065("ACT_11.AC6",	0xb965a,	0x7f96e),
		File1066("ACT_12.AC6",	0xadc8a,	0x7fae1),
		File1067("ACT_13.AC6",	0xafd72,	0x7fc3d),
		File1068("ACT_14.AC6",	0xb978a,	0x7fd9d),
		File1069("ACT_15.AC6",	0xb1942,	0x7ff10),
		File1070("ACT_16.AC6",	0xaf97c,	0x80074),
		File1071("ACT_17.AC6",	0xb2b88,	0x801d4),
		File1072("ACT_18.AC6",	0xaaf2a,	0x8033a),
		File1073("ACT_19.AC6",	0xb8a2a,	0x80490),
		File1074("ACT_20.AC6",	0xc6bbc,	0x80602),
		File1075("ACT_21.AC6",	0xc5a96,	0x80790),
		File1076("ACT_22.AC6",	0xa9080,	0x8091c),
		File1077("TENSHI_00.PAL",	0x1c00,	0x80a6f),
		File1078("TENSHI_00.TBL",	0xd54,	0x80a73),
		File1079("TENSHI_00_0.ARX",	0x74880,	0x80a75),
		File1080("TENSHI_00_1.ARX",	0x74880,	0x80b5f),
		File1081("TENSHI_01.PAL",	0x3c00,	0x80c49),
		File1082("TENSHI_01.TBL",	0x674,	0x80c51),
		File1083("TENSHI_01_0.ARX",	0x59580,	0x80c52),
		File1084("TENSHI_01_1.ARX",	0x59440,	0x80d05),
		File1085("TENSHI_02.PAL",	0x2000,	0x80db8),
		File1086("TENSHI_02.TBL",	0x564,	0x80dbc),
		File1087("TENSHI_02_0.ARX",	0x327c0,	0x80dbd),
		File1088("TENSHI_02_1.ARX",	0x326c0,	0x80e22),
		File1089("TENSHI_03.PAL",	0x2400,	0x80e87),
		File1090("TENSHI_03.TBL",	0xd04,	0x80e8c),
		File1091("TENSHI_03_0.ARX",	0x44300,	0x80e8e),
		File1092("TENSHI_03_1.ARX",	0x44300,	0x80f17),
		File1093("TENSHI_04.PAL",	0x2c00,	0x80fa0),
		File1094("TENSHI_04.TBL",	0x564,	0x80fa6),
		File1095("TENSHI_04_0.ARX",	0x45ac0,	0x80fa7),
		File1096("TENSHI_04_1.ARX",	0x45ac0,	0x81033),
		File1097("TENSHI_05.PAL",	0x2c00,	0x810bf),
		File1098("TENSHI_05.TBL",	0xa04,	0x810c5),
		File1099("TENSHI_05_0.ARX",	0x70340,	0x810c7),
		File1100("TENSHI_05_1.ARX",	0x70580,	0x811a8),
		File1101("TENSHI_06.PAL",	0x4800,	0x81289),
		File1102("TENSHI_06.TBL",	0xe34,	0x81292),
		File1103("TENSHI_06_0.ARX",	0x73a00,	0x81294),
		File1104("TENSHI_06_1.ARX",	0x73a00,	0x8137c),
		File1105("TENSHI_07.PAL",	0x4800,	0x81464),
		File1106("TENSHI_07.TBL",	0x1a44,	0x8146d),
		File1107("TENSHI_07_0.ARX",	0x6b840,	0x81471),
		File1108("TENSHI_07_1.ARX",	0x6b840,	0x81549),
		File1109("TENSHI_08.PAL",	0x3c00,	0x81621),
		File1110("TENSHI_08.TBL",	0x9f4,	0x81629),
		File1111("TENSHI_08_0.ARX",	0xa6d80,	0x8162b),
		File1112("TENSHI_08_1.ARX",	0xa6c40,	0x81779),
		File1113("TENSHI_09.PAL",	0x2800,	0x818c7),
		File1114("TENSHI_09.TBL",	0xca4,	0x818cc),
		File1115("TENSHI_09_0.ARX",	0x8b0c0,	0x818ce),
		File1116("TENSHI_09_1.ARX",	0x8b100,	0x819e5),
		File1117("TENSHI_10.PAL",	0x4400,	0x81afc),
		File1118("TENSHI_10.TBL",	0xcc4,	0x81b05),
		File1119("TENSHI_10_0.ARX",	0xaf600,	0x81b07),
		File1120("TENSHI_10_1.ARX",	0xaf600,	0x81c66),
		File1121("TENSHI_11.PAL",	0x1800,	0x81dc5),
		File1122("TENSHI_11.TBL",	0x884,	0x81dc8),
		File1123("TENSHI_11_0.ARX",	0x5cc00,	0x81dca),
		File1124("TENSHI_11_1.ARX",	0x5cc00,	0x81e84),
		File1125("TENSHI_12.PAL",	0x1c00,	0x81f3e),
		File1126("TENSHI_12.TBL",	0x504,	0x81f42),
		File1127("TENSHI_12_0.ARX",	0x63400,	0x81f43),
		File1128("TENSHI_12_1.ARX",	0x63500,	0x8200a),
		File1129("TENSHI_13.PAL",	0x3000,	0x820d1),
		File1130("TENSHI_13.TBL",	0xc44,	0x820d7),
		File1131("TENSHI_13_0.ARX",	0xa9300,	0x820d9),
		File1132("TENSHI_13_1.ARX",	0xa9500,	0x8222c),
		File1133("TENSHI_14.PAL",	0x1c00,	0x8237f),
		File1134("TENSHI_14.TBL",	0xfc4,	0x82383),
		File1135("TENSHI_14_0.ARX",	0xbbf00,	0x82385),
		File1136("TENSHI_14_1.ARX",	0xbbf00,	0x824fd),
		File1137("TENSHI_15.PAL",	0x3000,	0x82675),
		File1138("TENSHI_15.TBL",	0xdc4,	0x8267b),
		File1139("TENSHI_15_0.ARX",	0x80a40,	0x8267d),
		File1140("TENSHI_15_1.ARX",	0x80a40,	0x8277f),
		File1141("TENSHI_16.PAL",	0x3000,	0x82881),
		File1142("TENSHI_16.TBL",	0x714,	0x82887),
		File1143("TENSHI_16_0.ARX",	0x4b200,	0x82888),
		File1144("TENSHI_16_1.ARX",	0x4b200,	0x8291f),
		File1145("TENSHI_17.PAL",	0x9800,	0x829b6),
		File1146("TENSHI_17.TBL",	0x764,	0x829c9),
		File1147("TENSHI_17_0.ARX",	0x5ef80,	0x829ca),
		File1148("TENSHI_17_1.ARX",	0x5ef80,	0x82a88),
		File1149("TENSHI_18.PAL",	0xe800,	0x82b46),
		File1150("TENSHI_18.TBL",	0x724,	0x82b63),
		File1151("TENSHI_18_0.ARX",	0x71580,	0x82b64),
		File1152("TENSHI_18_1.ARX",	0x71580,	0x82c47),
		File1153("TENSHI_19.PAL",	0x1000,	0x82d2a),
		File1154("TENSHI_19.TBL",	0xfb4,	0x82d2c),
		File1155("TENSHI_19_0.ARX",	0xb84c0,	0x82d2e),
		File1156("TENSHI_19_1.ARX",	0xb8480,	0x82e9f),
		File1157("TENSHI_20.PAL",	0x3c00,	0x83010),
		File1158("TENSHI_20.TBL",	0x16f4,	0x83018),
		File1159("TENSHI_20_0.ARX",	0xb8dc0,	0x8301b),
		File1160("TENSHI_20_1.ARX",	0xb8dc0,	0x8318d),
		File1161("TENSHI_21.PAL",	0x6800,	0x832ff),
		File1162("TENSHI_21.TBL",	0x1064,	0x8330c),
		File1163("TENSHI_21_0.ARX",	0xa3880,	0x8330f),
		File1164("TENSHI_21_1.ARX",	0xa3880,	0x83457),
		File1165("TENSHI_22.PAL",	0x2000,	0x8359f),
		File1166("TENSHI_22.TBL",	0xe94,	0x835a3),
		File1167("TENSHI_22_0.ARX",	0xb5680,	0x835a5),
		File1168("TENSHI_22_1.ARX",	0xb5680,	0x83710),
		File1169("TENSHI_23.PAL",	0x0,	0x8387b),
		File1170("TENSHI_23.TBL",	0x0,	0x8387b),
		File428("EFFECT_00.PAL",	0x400,	0x751b8),
		File429("EFFECT_00.TBL",	0xa64,	0x751b9),
		File430("EFFECT_00_0.ARX",	0x7c4c0,	0x751bb);

		private int offset;
		private int size;

		ArcanaFiles(String s,int size,int offset)
		{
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
		anims = new ActFileSugoi(character);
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
		Character c = Loader.Characters.MILDRED;
		FileOutputStream fos = new FileOutputStream(new File(c.getName()+".ACT"));
		fos.write(c.getAnimationFile().array());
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
