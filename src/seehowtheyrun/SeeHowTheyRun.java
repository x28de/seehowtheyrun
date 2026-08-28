package seehowtheyrun;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionListener;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.Charset;

import javax.swing.JDesktopPane;
import javax.swing.JFrame;
import javax.swing.Timer;

public class SeeHowTheyRun implements MouseMotionListener {
	int zuganzSum = 113;  /* Summe in "zuganz" */
	int linanz = 8;  /* Anzahl Zuglinien */
	int [] lcpos = new int[3];
	int diffy;
	static int[] oldpos = {1, 1};
	int no=0;  /* orts-index */
	int fr=0;  /* from-ort */
	int to=0;  /* to-ort */
	int nz=0;  /* zug-index */
	int [] zugnr = new int[zuganzSum];  /* zug-nummer */
	int [] zuglin = new int[zuganzSum];  /* zug-linien */
	int lin=0;
	int [] zuganz = {0,17,17,12,18,16,19, 7, 7};
	int [] zugcol = {0, 2,10, 3, 5, 4, 9, 2, 4};
	String[] colorStrings = 						// no idea what color numbers were
		{"#ffffff", "",        "#ff0000", "#00ff00", "#0000ff", "#ffff00", "", "", "", "#ffa800", "#cc9900"};
	// white (dummy), 1 unused, red (line 1 & 7), green (line 3), blue (line 5 & 8), yellow (line 4), 6-8 unused, 
	// orange (line 6), brown (line 2) 
	int [] ortanz = {0, 9, 9, 7, 8, 9, 9, 9, 9};
	float t=3;      /* Zeit */
	
	float min;      /* Minuten */
	float tim;      /* Zeitangabe */
	int hrs;        /* ganzzahliger Teil von Zeitangaben */
	float prz;      /* Prozent d Strecke  */
	float [][] abf = new float[zuganzSum][9];  /* abfahrtszeiten */ 
	float [][] ank = new float[zuganzSum][9];  /* ankunftszeiten */ 
	String[][] ortsnam = {
			{"", "", "", "", "", "", "", "", ""}, 
			{"HH", "DO", "E ", "K ", "MZ", "F ", "WU", "N ", "PA"}, 
			{"DO", "E ", "K ", "MZ", "MA", "HD", "S ", "A ", "M "},
			{"B ", "BS", "GO", "FD", "F ", "MA", "KA", "  ", "  "}, 
			{"HH", "H ", "GO", "FD", "WU", "N ", "A ", "M ", "  "}, 
			{"B ", "BS", "H ", "DO", "W ", "K ", "MZ", "MA", "Bs"}, 
			{"HH", "H ", "GO", "FD", "F ", "MA", "S ", "A ", "M "}, 
			{"HH", "DO", "W ", "K ", "MZ", "F ", "WU", "N ", "PA"}, 
			{"B ", "BS", "H ", "DO", "E ", "K ", "MZ", "MA", "Bs"}};
	float [][] xkoor = new float[linanz+1][9];   /* koordinaten */
	float [][] ykoor = new float[linanz+1][9];   /* koordinaten */
	float [] ann = new float[2];    /* for annotate  */
	float [] pts = new float[2*zuganzSum];  /* points-array fuer polymarker-call */
	int ptsptr;                  /* pointer in pts */
	
	// Added
	JFrame mainWindow;
	int slowdown = 0;
	public Timer animationTimer = new Timer(100, new ActionListener() { 
	    public void actionPerformed (ActionEvent e) { 
			t=t+ (float) 0.007;      
			mainWindow.repaint();
	    } 
	});
		
	public static void main(String[] args) {
		new SeeHowTheyRun();
	}
	
	public SeeHowTheyRun() {

		/* Koordinaten einlesen (unelegant aber nur einmal) */
		
		InputStream koorInputStream = getClass().getResourceAsStream("koor.txt"); 
		String koorString = convertStreamToString(koorInputStream, Charset.forName("UTF-8"));
		String[] lines = koorString.split("\\r?\\n");
		for (int i = 0; i < lines.length; i++) {
			String[] fields = lines[i].split("\\s+");
			for (int j = 1; j < fields.length; j++) {
				int ort = j - 1;
				if (i % 2 == 0) {
					xkoor[i/2][ort] = Float.parseFloat(fields[j]);
				} else {
					ykoor[i/2][ort] = Float.parseFloat(fields[j]);
				}
			}
		}

		/* Fahrplan einlesen (unelegant aber nur einmal) */
		
		InputStream abfInputStream = getClass().getResourceAsStream("abf.txt"); 
		String abfString = convertStreamToString(abfInputStream, Charset.forName("UTF-8"));
		lines = abfString.split("\\r?\\n");
		for (int i = 0; i < lines.length; i++) {
			String[] fields = lines[i].split("\\s+");
			zugnr[i] = Integer.parseInt(fields[0]);
			zuglin[i] = Integer.parseInt(fields[1]);
			for (int j = 2; j < fields.length; j++) {
				int ort = j - 2;
				abf[i][ort] = Float.parseFloat(fields[j]);
			}
		}

		InputStream ankInputStream = getClass().getResourceAsStream("ank.txt"); 
		String ankString = convertStreamToString(ankInputStream, Charset.forName("UTF-8"));
		lines = ankString.split("\\r?\\n");
		for (int i = 0; i < lines.length; i++) {
			String[] fields = lines[i].split("\\s+");
			zugnr[i] = Integer.parseInt(fields[0]);
			zuglin[i] = Integer.parseInt(fields[1]);
			for (int j = 2; j < fields.length; j++) {
				int ort = j - 2;
				ank[i][ort] = Float.parseFloat(fields[j]);
			}
		}
		
		/* Eingaben zur Kontrolle ausgeben */
		for (int i = 0; i < abf.length; i++) {
			int lin=zuglin[i];
			System.out.println("Zug " + zugnr[i] + ", Linie " + lin);
			for (int j = 0; j < 9; j++) {
				System.out.println("In Ort " + ortsnam[lin][j] + " an um " + ank[i][j] + " Uhr");
				System.out.println("In Ort " + ortsnam[lin][j] + " ab um " + abf[i][j] + " Uhr");
			}
		}

		/* Minuten in Kommastellen umwandeln */
		/* primitiv, weil ich mit modf() nicht klarkomme */
		for (int nz=0; nz<zuganzSum; nz++) {
			for (int no=0; no<=8; no++)  {
				tim = abf[nz][no];
				hrs=0;	
				while (tim >= hrs) {hrs++;};
				hrs--;
				min=(int) tim-hrs;
				if (min>0) abf[nz][no] = (min/60)*100 + hrs;

				tim = ank[nz][no];
				hrs=0;
				while (tim >= hrs) {hrs++;};
				hrs--;
				min= (int) tim-hrs;
				if (min>0) ank[nz][no] = (min/60)*100 + hrs;
			}
		}
		
		/* Jetzt kommt Graphik  */
		
		mainWindow = new JFrame();
		mainWindow.setMinimumSize(new Dimension(700, 950));
		JDesktopPane graphPanel = new JDesktopPane() {
			private static final long serialVersionUID = 1L;
			public void paint(Graphics g) {
				draw(g);
			}
		};
		mainWindow.addMouseMotionListener(this);
		mainWindow.setBackground(Color.black);
		mainWindow.setVisible(true);
		mainWindow.add(graphPanel);
		animationTimer.start();	// originally, motion was generated by mouse movement
	}
	
	public void draw(Graphics g) {
		lin=1;
		while (lin<=6) {
			no=0;
			while (no<ortanz[lin]) {
				pts[2*no] = xkoor[lin][no];
				pts[2*no+1] = ykoor[lin][no];;
				no++;
			}
			
			/*   GPPLCI (zugcol[lin]);  */    /*  set color              */
			g.setColor(Color.white);
			
			//	GPPL2 (ortanz[lin],2,pts);
			gppl2(g, ortanz[lin], pts);
			
			// Postponed annotation AFTER lines for better readability
			no = 0;
			while (no<ortanz[lin]) {
				ann[0] = xkoor[lin][no];
				ann[1] = ykoor[lin][no];
				/*   GPAN2(ann,2,ortsnam[lin][no]);  */
				int x = (int) (255 + ann[0] * 500);
				int y = (int) (400 - ann[1] * 500);
				g.setColor(Color.white);
				g.drawString(ortsnam[lin][no], x, y);
				no++;
			}
			lin++;
		}
		
		if (t>=24) t=0;         
		t = t + (float) 0.07;                
		if (diffy < 0) diffy=-diffy;
		/*  t=t+diffy*100;  */
		System.out.println(String.format("%.2f Uhr", t));    

		/* Position bestimmen */
		for (int nz=0; nz<zuganzSum; nz++) {

			/* To ist letzter Ort, dessen Abfahrtszeit noch nicht vorbei ist */
			/* also such vorwaerts, bis abf > t */
			no=0;
			do {
				to=no;
				if (abf[nz][no++] >= t) break;
			} while (no<=8);

			/* From ist erster Ort, dessen Ankunftszeit vorbei ist */
			/* also such rueckwaerts, bis ank < t */
			no=8;
			do {
				fr=no;
				if (ank[nz][no--] <= t) break;
			} while (no>=0);

			tim = ank[nz][to] - abf[nz][fr];
			prz = 100;
			if (tim > 0) prz = (t - abf[nz][fr])/tim*100;

			lin=zuglin[nz];

			float x = xkoor[lin][fr] + (xkoor[lin][to]-xkoor[lin][fr]) *prz/100;
			float y = ykoor[lin][fr] + (ykoor[lin][to]-ykoor[lin][fr]) *prz/100;
			if (prz % 100 == 0) x = Integer.MAX_VALUE;

			/*  printf("Um %f Uhr hat er die Koordinaten %f und %f\n", t, x, y); */
			// System.out.println("Um " + t + " Uhr hat er die Koordinaten " + x + " und " + y);

			pts[2*nz] = x;
			pts[2*nz+1] = y;
		};
		
		ptsptr=0;
		lin=0;
		while (lin<=linanz) {
			// GPPMCI (zugcol[lin]);   /* set color                  */
			g.setColor(Color.decode(colorStrings[zugcol[lin]]));
			
			// GPPM2 (zuganz[lin],2,&pts[ptsptr]);
			gppm2(g, zuganz[lin], pts, ptsptr);
			
			ptsptr=ptsptr+2*zuganz[lin];   /* naechste Zuglinie    */
			lin++;
		}
	}
	
	// trying to guess what GPPL2 did (polyline?)
	public void gppl2(Graphics g, int ortanz, float[] pts) {
		int x1 = -1;
		int y1 = -1;
		int x2 = -1;
		int y2 = -1;
		boolean first = true;
		for (int no = 0; no < ortanz; no++) {
			float xfloat = pts[2 * no];
			float yfloat = pts[2 * no + 1];
			x2 = (int) (250 + xfloat * 500);
			y2 = (int) (400 - yfloat * 500);
			if (first) {
				first = false;
				x1 = x2;
				y1 = y2;
				continue;
			} else {
				g.drawLine(x1, y1, x2, y2);
				x1 = x2;
				y1 = y2;
			}
		}
	}
	
	// trying to guess what GPPM2 did (poly-marker)
	public void gppm2(Graphics g, int zuganz, float[] pts, int ptsptr) {
		int x = -1;
		int y = -1;
		for (int nz = 0; nz < zuganz; nz++) {
			float xfloat = pts[ptsptr + 2* nz];
			float yfloat = pts[ptsptr + 2*nz + 1];
			x = (int) (250 + xfloat * 500);
			y = (int) (400 - yfloat * 500);
			if (x >= Integer.MAX_VALUE) continue;
			g.fillOval(x - 5, y - 5, 10, 10);
//			g.drawString(zugnr[ptsptr/2 + nz] + "", x + 10, y);
		}
	}
	
	private String convertStreamToString(InputStream is, Charset charset) {
    	
        //
        // From http://kodejava.org/how-do-i-convert-inputstream-to-string/
        // ("To convert the InputStream to String we use the
        // Reader.read(char[] buffer) method. We iterate until the
        // Reader return -1 which means there's no more data to
        // read. We use the StringWriter class to produce the string.")
    	
    	if (is != null) {
    		Writer writer = new StringWriter();
    		char[] buffer = new char[1024];
    		Reader reader = null;;
    		
   			reader = new BufferedReader(
   					new InputStreamReader(is, charset));	

    		int n;
    		try {
    			while ((n = reader.read(buffer)) != -1) {
    				writer.write(buffer, 0, n);
    			}
    		} catch (IOException e) {
    			System.out.println("Error IE117 " + e);
    			try {
    				writer.close();
    			} catch (IOException e1) {
    				System.out.println("Error IE118 " + e1);
    			}
    		} finally {
    			try {
    				is.close();
    			} catch (IOException e) {
    				System.out.println("Error IE119 " + e);
    			}
    		}
    		String convertedString = writer.toString();
    		return convertedString;
    	} else {        
    		return "";
    	}
    }

	public void mouseDragged(MouseEvent arg0) {
		slowdown++;
		if (slowdown % 10 != 0) return;	// slow down modern mouse
		lcpos[0] = arg0.getX();
		lcpos[1] = arg0.getY();
		if (lcpos[0] != oldpos[0] || lcpos[1] != oldpos[1]) {
			diffy = lcpos[1] - oldpos[1];   
			oldpos[0] = lcpos[0];   
			oldpos[1] = lcpos[1];   
			if (t>=24) t=0;         
			t=t+ (float) 0.007;                
			if (diffy < 0) diffy=-diffy;
			mainWindow.repaint();
		}
	}
	    
	public void mouseMoved(MouseEvent arg0) {
	}
}
