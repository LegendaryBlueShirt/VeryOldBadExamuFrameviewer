package GUI;

public class Animator implements Runnable {

	final double FPS = 60.0;
	private int framecount;
	private long starttime;
	FrameViewer mainApp;
	boolean running = false;
	
	Animator(FrameViewer main) {
		mainApp = main;
	}
	
	@Override
	public void run() {
		framecount = 0;
		starttime = System.nanoTime();
		running = true;
		long nextframe = (long) (starttime+(framecount*1000000000.0/FPS));
		while(true)
		{
			if(nextframe<= System.nanoTime())
			{
				if(running)
					mainApp.update();
				framecount++;
				nextframe = (long) (starttime+(framecount*1000000000.0/FPS));
			}
			Thread.yield();
		}
	}
	
	public void setRunning(boolean running) {
		this.running = running;
	}
	
	public boolean isRunning() {
		return running;
	}
}
