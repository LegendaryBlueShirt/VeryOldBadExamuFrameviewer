//package Arcana3Console;
//
//import java.awt.Component;
//import java.awt.event.ActionEvent;
//import java.awt.event.ActionListener;
//import java.io.BufferedReader;
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.io.InputStreamReader;
//import java.nio.ByteBuffer;
//import java.util.ArrayList;
//
//import javax.swing.JFileChooser;
//import javax.swing.JMenu;
//import javax.swing.JMenuBar;
//import javax.swing.JMenuItem;
//
//import Generic.Animation;
//import Generic.Character;
//import Generic.Loadable;
//import Util.FileTools;
//
//public class Loader extends Loadable implements ActionListener{
//	static Loader assets;
//	JMenu boxes;
//	final static String SEPARATOR = System.getProperty("file.separator");
//	public enum Characters implements Character, consoleCharacter {
//		HEART	("Heart Aino","chara",0),
//		SAKI	("Saki Tsuzura","chara",1),
//		KAMUI	("Kamui Tokinomiya","chara",2),
//		KONOHA	("Konoha","chara",3),
//		MAORI	("Maori Kasuga","chara",4),
//		MEIFANG	("Mei-Fang","chara",5),
//		LILICA	("Lilica Felchenerow","chara",6),
//		LIESELOTTE	("Lieselotte Achenbach","chara",7),
//		YORIKO	("Yoriko Yasuzumi","chara",8),
//		KIRA	("Kira Daidohji","chara",9),
//		FIONA	("Fiona Mayfield","chara",10),
//		PETRA	("Petra Johanna Lagerkvist","chara",12),
//		ZENIA	("Zenia Valov","chara",13),
//		ANGELIA	("Angelia Avallone","chara",14),
//		ELSA	("Elsa La Conti","chara",15),
//		CLARICE	("Clarice Di Lanza","chara",16),
//		CATHERINE	("Catherine Kyobashi","chara",17),
//		DOROTHY	("Dorothy Albright","chara",18),
//		AKANE	("Akane Inuwaka","chara",20),
//		NAZUNA	("Nazuna Inuwaka","chara",21),
//		PARACE	("Parace L'sia","chara",22),
//		SCHARLACHROT	("Scharlachrot","chara",23),
//		EKO	("Eko","chara",24),
//		WEISS	("Weiss","chara",25),
//		RAGNAROK	("Ragnarok","chara",27),
//		//EFFECT	("Effects","effect",0,11,1,10), Will Fix Some Other Time
//		LOVE	("Love - Partinias","tenshi",0),
//		LIGHTNING	("Lightning - Bhanri","tenshi",1),
//		TIME	("Time - Anutpada","tenshi",2),
//		PLANT	("Plant - Moriomoto","tenshi",3),
//		EARTH	("Earth - Ohtsuchi","tenshi",4),
//		FIRE	("Fire - Lang-Gong","tenshi",5),
//		WIND	("Wind - Tempestas","tenshi",6),
//		DARK	("Dark - Gier","tenshi",7),
//		EVIL	("Evil - Dieu Mort","tenshi",8),
//		WATER	("Water - Niptra","tenshi",9),
//		METAL	("Metal - Oreichalkos","tenshi",10),
//		HOLY	("Holy - Zillael","tenshi",12),
//		ICE	("Ice - Almacia","tenshi",13),
//		HALO	("Halo - Mildred","tenshi",14),
//		PUNISHMENT	("Punishment - Koshmar","tenshi",15),
//		SIN	("Sin - Sorwat'","tenshi",16),
//		MAGNET	("Magnetism - Medein","tenshi",17),
//		MIRROR	("Mirror - Heliogabalus","tenshi",18),
//		HALOB	("Halo - Mildred (Boss)","tenshi",19),
//		TONE	("Tone - Phenex","tenshi",20),
//		FLOWER	("Flower - Kayatushime","tenshi",21),
//		FENRIR	("Fenrir - Baldur","tenshi",23),
//		LUCK	("Luck - Saligrama","tenshi",24),
//		TYR	("Tyr - Gottfried","tenshi",25),
//		FENRIRB	("Fenrir - Baldur (Boss)","tenshi",26),
//		ARAGNAROK	("Ragnarok - Ragnarok","tenshi",27);
//
//		Loader assets = Loader.getInstance();
//	    private int num;
//	    private String name;
//	    private String subfolder;
//	    PACLoader mainPack,extraPack;
//	    Characters(String name,String subfolder,int num) {
//	        this.num = num;
//	        this.subfolder=subfolder;
//	        this.name = name;
//	        setArchives();
//	    }
//	    private void setArchives()
//	    {
//	    	String root = assets.root.getAbsolutePath()+SEPARATOR;
//	    	String sprite1="",sprite2="";
//			if(subfolder.equals("chara"))
//			{
//				sprite1 = String.format("%schara%schara_split_%02d.pac", root,SEPARATOR,num);
//				sprite2 = String.format("%schara_effect%schara%02de.pac", root,SEPARATOR,num);
//			}
//			else if(subfolder.equals("tenshi"))
//			{
//				sprite1 = String.format("%stenshi%stenshi_%02d.pac", root,SEPARATOR,num);
//				sprite2 = String.format("%stenshi_effect%stenshi_%02de.pac", root,SEPARATOR,num);
//			}
//
//			try {
//				mainPack = new PACLoader(new File(sprite1));
//			} catch (IOException e) {
//				System.err.println("Could not load file "+sprite1);
//				e.printStackTrace();
//			}
//			try {
//				extraPack = new PACLoader(new File(sprite2));
//			} catch (IOException e) {
//				System.err.println("Could not load file "+sprite2);
//				e.printStackTrace();
//			}
//	    }
//		public PACLoader getSpriteArchive() {
//			return mainPack.getSubFileByName("palimg.pac");
//		}
//		public PACLoader getSpriteArchive2() {
//			return extraPack.getSubFileByName("2_dxt.pac");
//		}
//		public ByteBuffer getAnimationFile() {
//			String root = assets.root.getAbsolutePath()+SEPARATOR;
//			String filename = String.format("%s%s%sact_%02d.pk3",
//					root,subfolder,SEPARATOR,num);
//			return FileTools.openFile(filename);
//		}
//		public PACLoader getPaletteArchive() {
//			return mainPack.getSubFileByName("paldata.pac");
//		}
//		public PACLoader getPaletteArchive2() {
//			return extraPack.getSubFileByName("5_rgb_pal.pac");
//		}
//		public ByteBuffer getSpriteTable() {
//			return mainPack.getSubFileByName("tbldata.pac").getData(0);
//		}
//		public ByteBuffer getSpriteTable2() {
//			return extraPack.getSubFileByName("4_tbl.pac").getData(0);
//		}
//		public String getName() {
//			return name;
//		}
//		@Override
//		public ByteBuffer getSpriteFile() {
//			// TODO Auto-generated method stub
//			return null;
//		}
//		@Override
//		public ByteBuffer getSpriteFile2() {
//			// TODO Auto-generated method stub
//			return null;
//		}
//		@Override
//		public ByteBuffer getPaletteFile() {
//			// TODO Auto-generated method stub
//			return null;
//		}
//		@Override
//		public ByteBuffer getPaletteFile2() {
//			// TODO Auto-generated method stub
//			return null;
//		}
//		@Override
//		public boolean hasExtra() {
//			// TODO Auto-generated method stub
//			return true;
//		}
//	}
//	JFileChooser chooser = new JFileChooser();
//	File root=null;
//	boolean loaded = false;
//	ActFile3Console anims;
//	public void showDialog(Component parent) {
//		chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
//        int returnVal = chooser.showOpenDialog(parent);
//        if(returnVal == JFileChooser.APPROVE_OPTION) {
//        	assets.setFile(chooser.getSelectedFile());
//        	if(!loaded)
//        		initMenu();
//    		//Now we can load the character.
//        	loaded=true;
//        }
//	}
//	public void setFile(File f)
//	{
//		assets.root = f;
//	}
//	public static Loader getInstance(){
//		if(assets == null)
//			assets = new Loader();
//		return assets;
//	}
//	public static void removeInstance(){
//		assets = null;
//	}
//	@Override
//	public ArrayList<Animation> getAnimations(Character c) {
//		anims = new ActFile3Console(c);
//		return anims.getAnimations();
//	}
//
//	@Override
//	public Character[] getCharacters() {
//		if(loaded)
//			return Loader.Characters.values();
//		return new Character[0];
//	}
//
//	@Override
//	public void setPalette(int n) {
//		if(loaded)
//			if(anims != null)
//				anims.setPalette(n);
//	}
//
//	@Override
//	public int getMaxPalettes() {
//		return anims.getMaxPalettes();
//	}
//	public void addMenu(JMenuBar menubar)
//	{
//		menubar.add(boxes);
//	}
//	public void initMenu() {
//		boxes = new JMenu("Show Boxes");
//		JMenuItem push = new JMenuItem("Push Box");
//		JMenuItem hitbox = new JMenuItem("Collision Boxes");
//		JMenuItem attack = new JMenuItem("Attack Boxes");
//		JMenuItem clash = new JMenuItem("Clash Boxes");
//		JMenuItem proj = new JMenuItem("Projectile Deflect Boxes");
//		JMenuItem misc = new JMenuItem("Miscellaneous Boxes");
//
//		push.addActionListener(this);
//		hitbox.addActionListener(this);
//		attack.addActionListener(this);
//		clash.addActionListener(this);
//		proj.addActionListener(this);
//		misc.addActionListener(this);
//
//		boxes.add(push);
//		boxes.add(hitbox);
//		boxes.add(attack);
//		boxes.add(clash);
//		boxes.add(proj);
//		boxes.add(misc);
//
//		flags = new boolean[6];
//		for(int n = 0;n < 6;n++)
//		{
//			flags[n] = true;
//		}
//	}
//	public void removeMenu(JMenuBar menubar)
//	{
//		menubar.remove(boxes);
//	}
//	@Override
//	public void actionPerformed(ActionEvent arg0) {
//		String command = arg0.getActionCommand();
//		if(command.equals("Push Box"))
//		{
//			flags[0] = !flags[0];
//		}
//		else if(command.equals("Collision Boxes"))
//		{
//			flags[1] = !flags[1];
//		}
//		else if(command.equals("Attack Boxes"))
//		{
//			flags[2] = !flags[2];
//		}
//		else if(command.equals("Clash Boxes"))
//		{
//			flags[3] = !flags[3];
//		}
//		else if(command.equals("Projectile Deflect Boxes"))
//		{
//			flags[4] = !flags[4];
//		}
//		else if(command.equals("Miscellaneous Boxes"))
//		{
//			flags[5] = !flags[5];
//		}
//	}
//}
