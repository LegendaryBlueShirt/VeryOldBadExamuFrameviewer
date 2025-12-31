package Generic;

public class Animation {
	protected Frame[] frames;
	protected String name;
	int index,position = 0,runningtotal;
	public Animation(int frames,int index)
	{
		this.frames = new Frame[frames];
		this.index = index;
	}
	public int getIndex()
	{
		return index;
	}
	public String getName()
	{
		return name;
	}
	public void setName(String n)
	{
		this.name = n;
	}
	public int getFrameNum(int time)
	{
		if(frames.length == 0)
		{
			return 0;
		}
		else if(frames.length==1)
		{
			return 0;
		}
		else
		{
			int running = time;
			int result = 0;
			while(running > 0)
			{
				if(frames[result]==null)
				{
					result++;
				}
				else
				{
					if(running > frames[result].getDuration())
						running-= frames[result++].getDuration();
					else
						break;
				}
				if(result >= frames.length)
				{
					if(running==time)
					{
						return 0;
					}
					else
					{
						result = 0;
					}
				}
			}
			return result;
		}
	}
	public Frame getFrame(int framenum)
	{
		while(framenum < 0)
		{
			framenum += frames.length;
		}
		while((framenum >= frames.length))
		{
			framenum -= frames.length;
		}
		if(frames[framenum] != null)
			frames[framenum].setTotalTime(runningtotal);
		return frames[framenum];
	}
	public Frame[] getFrames()
	{
		return frames;
	}
	public void addFrame(Frame f)
	{
		frames[position++] = f;
		if(f!= null) {
			f.setBeforeTime(runningtotal);
			runningtotal+=f.getDuration();}
	}
	public void freeMemory() {
		for(Frame f:frames)
		{
			if(f!= null)
			{
				SpriteMetaData s = f.getSpriteData();
				if(s!=null)
				{
					Sprite p = s.getSprite();
					if(p != null)
						p.freeMemory();
				}
			}
		}
	}
}
