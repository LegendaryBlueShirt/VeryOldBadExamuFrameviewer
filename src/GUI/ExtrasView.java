package GUI;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.filechooser.FileNameExtensionFilter;

import Arcana.TblFile;
import Arcana3.TblFile3;
import Arcana2.TblFile2;

import Generic.Sprite;

public class ExtrasView extends JPanel implements ActionListener, ListSelectionListener {
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	static JMenuBar menubar;
	JFileChooser jfc = new JFileChooser();
	final FileNameExtensionFilter tblFilter = new FileNameExtensionFilter(
            "Arcana Heart Files", "tbl");
	JList list;
	View view;
	ExtrasView()
	{
		initGUI();
	}
	
	void initGUI()
	{
		setLayout(new BorderLayout());
		jfc.setCurrentDirectory(new File("./"));
		
		
		menubar = new JMenuBar();
		JMenu file = new JMenu("File");
		file.setMnemonic(KeyEvent.VK_ALT);
		
		JMenuItem loadTbl3 = new JMenuItem("Load AH3 TBL File");
		loadTbl3.addActionListener(this);
		file.add(loadTbl3);
		
		JMenuItem loadTbl2 = new JMenuItem("Load AH2 TBL File");
		loadTbl2.addActionListener(this);
		file.add(loadTbl2);
		
		JMenuItem saveImg = new JMenuItem("Save Image");
		saveImg.setMnemonic(KeyEvent.VK_S);
		saveImg.addActionListener(this);
		file.add(saveImg);
		
		menubar.add(file);
		
		list = new JList();
		list.addListSelectionListener(this);
		JScrollPane scrollpane = new JScrollPane(list);
		add(scrollpane,BorderLayout.WEST);
		view = new View();
		add(view,BorderLayout.CENTER);
	}
	public static void main(String args[])throws IOException
	{
		JFrame window = new JFrame("Arcana Heart Viewer");
		window.setSize(new Dimension(800,600));
		window.setContentPane(new ExtrasView());
		window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
		window.setJMenuBar(menubar);
		window.setVisible(true);
	}

	@Override
	public void valueChanged(ListSelectionEvent arg0) {
		view.setSprite((Sprite) list.getSelectedValue());
	}

	@Override
	public void actionPerformed(ActionEvent arg0) {
		String action = arg0.getActionCommand();
		if(action.equals("Load AH3 TBL File"))
		{
			jfc.setFileFilter(tblFilter);
			jfc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        	int returnVal = jfc.showOpenDialog(this);
        	if(returnVal == JFileChooser.APPROVE_OPTION) {
        		TblFile tblfile = new TblFile3(jfc.getSelectedFile());
        		ArrayList<Sprite> sprites = tblfile.getSprites();
        		sprites.remove(0);
        		list.setListData(sprites.toArray());
        		list.ensureIndexIsVisible(0);
        		list.setSelectedIndex(0);
        	}
		}
		else if(action.equals("Load AH2 TBL File"))
		{
			jfc.setFileFilter(tblFilter);
			jfc.setFileSelectionMode(JFileChooser.FILES_ONLY);
        	int returnVal = jfc.showOpenDialog(this);
        	if(returnVal == JFileChooser.APPROVE_OPTION) {
        		TblFile tblfile = new TblFile2(jfc.getSelectedFile());
        		ArrayList<Sprite> sprites = tblfile.getSprites();
        		sprites.remove(0);
        		list.setListData(sprites.toArray());
        		list.ensureIndexIsVisible(0);
        		list.setSelectedIndex(0);
        	}
		}
		else if(action.equals("Save Image"))
		{
			Sprite s = (Sprite) list.getSelectedValue();
			if(s != null)
			try {
				ImageIO.write(s.getBufferedImage(), "png", new File(s.getName()+".png"));
			} catch (IOException e) {
				System.err.println("Could not save image!");
			}
		}
	}
}

class View extends JPanel implements MouseListener,MouseMotionListener{
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	BufferedImage img;
	int x=0,y=0;
	
	Point tempaxis,start,end;
	
	View()
	{
		addMouseListener(this);
		addMouseMotionListener(this);
	}
	
	public void mouseClicked(MouseEvent e)
	{
		
	}
	public void mouseMoved(MouseEvent e)
	{
		
	}
	public void mouseDragged(MouseEvent e)
	{
		end = e.getPoint();
		double deltax = end.getX()-start.getX();
		double deltay = end.getY()-start.getY();
		x = (int)deltax + (int)tempaxis.getX();
		y = (int)deltay + (int)tempaxis.getY();
		repaint();
	}
	public void mouseReleased(MouseEvent e)
	{
		
	}
	public void mouseEntered(MouseEvent e)
	{
		
	}
	public void mousePressed(MouseEvent e)
	{
		tempaxis = new Point(x,y);
		start = e.getPoint();
	}
	public void mouseExited(MouseEvent e)
	{
		
	}
	public void setSprite(Sprite s)
	{
		if(s != null)
			img= s.getBufferedImage();
		repaint();
	}
	public void paintComponent(Graphics g)
    {
		g.clearRect(0, 0, getWidth(), getHeight());
		if(img != null){
			g.drawImage(img, x,y, null);}
    }
}