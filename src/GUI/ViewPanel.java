package GUI;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import javax.swing.JPanel;

import Generic.Frame;

public class ViewPanel extends JPanel implements ActionListener,MouseListener,MouseMotionListener
{
	/**
	 * 
	 */	
	Point tempaxis,start,end;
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
		setAxisx((int)deltax + (int)tempaxis.getX());
		setAxisy((int)deltay + (int)tempaxis.getY());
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
		tempaxis = new Point(axisx,axisy);
		start = e.getPoint();
	}
	public void mouseExited(MouseEvent e)
	{

	}

	int axisx,axisy;
	double movx,movy,xvel,yvel,xacc,yacc;
	boolean flags[] = new boolean[6];
	boolean axis=true,debug=true,clsn1=true,clsn2=true,clsnmisc=true;
	private static final long serialVersionUID = 1L;
	Frame frame;
	Graphics buffer;
	public void setFlags(boolean[] flags)
	{
		this.flags = flags;
	}
	public void setShowAxis(boolean b)
	{
		axis = b;
	}
	public void setShowDebug(boolean b)
	{
		debug = b;
	}
	public void resetMove() {
		movx = 0;
		movy = 0;
		xacc = 0;
		yacc = 0;
		xvel = 0;
		yvel = 0;
	}
	public void setXvel(double x) {
		xvel = x;
	}
	public void setYvel(double y) {
		yvel = y;
		if(yacc == 0)
			if(yvel != 0)
				yacc = 1;
	}
	public void setXacc(double x) {
		xacc = x;
	}
	public void setYacc(double y) {
		yacc = y;
		/*if(yvel != 0)
	    		yacc -= 1;*/
	}
	public void addXvel(double x) {
		xvel += x;
	}
	public void addYvel(double y) {
		yvel += y;
	}
	public void addXacc(double x) {
		xacc += x;
	}
	public void addYacc(double y) {
		yacc += y;
	}
	public int getAxisx() {
		return axisx;
	}
	public void setAxisx(int axisx) {
		this.axisx = axisx;
	}
	public int getAxisy() {
		return axisy;
	}
	public void setAxisy(int axisy) {
		this.axisy = axisy;
	}
	public ViewPanel()
	{
		setBackground(Color.gray);
		axisx = 384;
		axisy = 400;
		addMouseListener(this);
		addMouseMotionListener(this);
		setFocusable(true);
	}
	public void setFrame(Frame f)
	{
		this.frame = f;
		xvel += xacc;
		yvel -= yacc;
		movx += xvel;
		movy -= yvel;
		repaint();
	}
	public void paintComponent(Graphics g)
	{
		Graphics2D graphics = (Graphics2D)g;
		g.setColor(Color.gray);
		g.fillRect(0, 0, getWidth(), getHeight());
		if(frame != null)
		{
			//boolean[] flags = {clsn1,clsn2,clsnmisc};
			frame.drawSelf(graphics,(int) (axisx+movx),(int) (axisy+movy),flags);
			frame.drawInfo(graphics,axisx,axisy);
			if(debug)
			{
				frame.drawDebug(graphics,5, getHeight()-120);
			}
			graphics.setPaintMode();
			g.setColor(Color.black);
			g.drawString(String.format("Duration - %d",
					frame.getDuration()), getWidth()-100, getHeight()-200);
			g.drawString(String.format("Frame %d/%d", 
					frame.getBeforeTime()+1,frame.getTotalTime()),
					getWidth()-100, getHeight()-180);
			if(axis)
			{
				g.setColor(Color.green);
				g.fillRect(axisx-1, axisy-5, 3, 11);
				g.fillRect(axisx-5, axisy-1, 11, 3);
				if(debug)
				{
					g.setColor(Color.black);
					g.drawString(frame.getSpriteData().getProperty("xaxis")
							+", "+
							frame.getSpriteData().getProperty("yaxis"),axisx-1, axisy-5);
				}
			}
		}
	}
	@Override
	public void actionPerformed(ActionEvent arg0) {
		// TODO Auto-generated method stub
		String command = arg0.getActionCommand();
		if(command.equals("axis")){
			axis = !axis;
		}else if(command.equals("debug")){
			debug = !debug;
		}
	}
}
