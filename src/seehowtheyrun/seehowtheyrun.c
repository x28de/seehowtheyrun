/*--------------------------------------------------------------*/
/* graPHIGS Start-Up : adding simple input                      */
#include <afmnc.h>                     /* graPHIGS include file */
#include <stdio.h>

#define ZUGANZ 113  /* Summe in "zuganz" */
#define LINANZ 8  /* Anzahl Zuglinien */
 
main() {
  int wsid = 1, viewid = 0, strid = 1;
  int lcview,major,class,minor;
  float lcpos[3],diffy;
  static float oldpos[2] = {1.0,1.0};

  FILE *fp;
  int no=0;  /* orts-index */
  int fr=0;  /* from-ort */
  int to=0;  /* to-ort */
  int nz=0;  /* zug-index */
  int zugnr[ZUGANZ];  /* zug-nummer */
  int zuglin[ZUGANZ];  /* zug-linien */
  int lin=0,lindmy,col,ct=0;   /* gemischtes */
  int zuganz[LINANZ+1] = {0,17,17,12,18,16,19, 7, 7};
  int zugcol[LINANZ+1] = {0, 2,10, 3, 5, 4, 9, 2, 4};
  int ortanz[LINANZ+1] = {0, 9, 9, 7, 8, 9, 9, 9, 9};
  float t=0;      /* Zeit */
  float min;      /* Minuten */
  float tim;      /* Zeitangabe */
  int hrs;        /* ganzzahliger Teil von Zeitangaben */
  float prz;      /* Prozent d Strecke  */
  float abf[ZUGANZ][9];  /* abfahrtszeiten */ 
  float ank[ZUGANZ][9];  /* ankunftszeiten */ 
  int i;
  char ortsnam[LINANZ+1][9][2];
  float xkoor[LINANZ+1][9];   /* koordinaten */
  float ykoor[LINANZ+1][9];
  float ann[2];    /* for annotate  */

  static float x,y;
  static float pts[2*ZUGANZ];  /* points-array fuer polymarker-call */
  int ptsptr;                  /* pointer in pts */

/* Koordinaten einlesen (unelegant aber nur einmal) */

  fp = fopen("KOOR","r");
  while (lin<LINANZ+1) {
    fscanf(fp,"%d %f %f %f %f %f %f %f %f %f",&lindmy,
                 &xkoor[lin][0],
                 &xkoor[lin][1],
                 &xkoor[lin][2],
                 &xkoor[lin][3],
                 &xkoor[lin][4],
                 &xkoor[lin][5],
                 &xkoor[lin][6],
                 &xkoor[lin][7],
                 &xkoor[lin][8]);
    fscanf(fp,"%d %f %f %f %f %f %f %f %f %f",&lindmy,
                 &ykoor[lin][0],
                 &ykoor[lin][1],
                 &ykoor[lin][2],
                 &ykoor[lin][3],
                 &ykoor[lin][4],
                 &ykoor[lin][5],
                 &ykoor[lin][6],
                 &ykoor[lin][7],
                 &ykoor[lin][8]);
    lin++;
  }
  fclose(fp);

  strncpy(ortsnam[1][0],"HH",2);
  strncpy(ortsnam[1][1],"DO",2);
  strncpy(ortsnam[1][2],"E ",2);
  strncpy(ortsnam[1][3],"K ",2);
  strncpy(ortsnam[1][4],"MZ",2);
  strncpy(ortsnam[1][5],"F ",2);
  strncpy(ortsnam[1][6],"WU",2);
  strncpy(ortsnam[1][7],"N ",2);
  strncpy(ortsnam[1][8],"PA",2);

  strncpy(ortsnam[2][0],"DO",2);
  strncpy(ortsnam[2][1],"E ",2);
  strncpy(ortsnam[2][2],"K ",2);
  strncpy(ortsnam[2][3],"MZ",2);
  strncpy(ortsnam[2][4],"MA",2);
  strncpy(ortsnam[2][5],"HD",2);
  strncpy(ortsnam[2][6],"S ",2);
  strncpy(ortsnam[2][7],"A ",2);
  strncpy(ortsnam[2][8],"M ",2);

  strncpy(ortsnam[3][0],"B ",2);
  strncpy(ortsnam[3][1],"BS",2);
  strncpy(ortsnam[3][2],"GO",2);
  strncpy(ortsnam[3][3],"FD",2);
  strncpy(ortsnam[3][4],"F ",2);
  strncpy(ortsnam[3][5],"MA",2);
  strncpy(ortsnam[3][6],"KA",2);
  strncpy(ortsnam[3][7],"  ",2);
  strncpy(ortsnam[3][8],"  ",2);

  strncpy(ortsnam[4][0],"HH",2);
  strncpy(ortsnam[4][1],"H ",2);
  strncpy(ortsnam[4][2],"GO",2);
  strncpy(ortsnam[4][3],"FD",2);
  strncpy(ortsnam[4][4],"WU",2);
  strncpy(ortsnam[4][5],"N ",2);
  strncpy(ortsnam[4][6],"A ",2);
  strncpy(ortsnam[4][7],"M ",2);
  strncpy(ortsnam[4][8],"  ",2);

  strncpy(ortsnam[5][0],"B ",2);
  strncpy(ortsnam[5][1],"BS",2);
  strncpy(ortsnam[5][2],"H ",2);
  strncpy(ortsnam[5][3],"DO",2);
  strncpy(ortsnam[5][4],"W ",2);
  strncpy(ortsnam[5][5],"K ",2);
  strncpy(ortsnam[5][6],"MZ",2);
  strncpy(ortsnam[5][7],"MA",2);
  strncpy(ortsnam[5][8],"Bs",2);

  strncpy(ortsnam[6][0],"HH",2);
  strncpy(ortsnam[6][1],"H ",2);
  strncpy(ortsnam[6][2],"GO",2);
  strncpy(ortsnam[6][3],"FD",2);
  strncpy(ortsnam[6][4],"F ",2);
  strncpy(ortsnam[6][5],"MA",2);
  strncpy(ortsnam[6][6],"S ",2);
  strncpy(ortsnam[6][7],"A ",2);
  strncpy(ortsnam[6][8],"M ",2);

  strncpy(ortsnam[7][0],"HH",2);
  strncpy(ortsnam[7][1],"DO",2);
  strncpy(ortsnam[7][2],"W ",2);
  strncpy(ortsnam[7][3],"K ",2);
  strncpy(ortsnam[7][4],"MZ",2);
  strncpy(ortsnam[7][5],"F ",2);
  strncpy(ortsnam[7][6],"WU",2);
  strncpy(ortsnam[7][7],"N ",2);
  strncpy(ortsnam[7][8],"PA",2);

  strncpy(ortsnam[8][0],"B ",2);
  strncpy(ortsnam[8][1],"BS",2);
  strncpy(ortsnam[8][2],"H ",2);
  strncpy(ortsnam[8][3],"DO",2);
  strncpy(ortsnam[8][4],"E ",2);
  strncpy(ortsnam[8][5],"K ",2);
  strncpy(ortsnam[8][6],"MZ",2);
  strncpy(ortsnam[8][7],"MA",2);
  strncpy(ortsnam[8][8],"Bs",2);


/* Fahrplan einlesen (unelegant aber nur einmal) */

  fp = fopen("ABF","r");
  while (fscanf(fp,"%d %d %f %f %f %f %f %f %f %f %f",
                &zugnr[nz],
                &zuglin[nz],
                &abf[nz][0],
                &abf[nz][1],
                &abf[nz][2],
                &abf[nz][3],
                &abf[nz][4],
                &abf[nz][5],
                &abf[nz][6],
                &abf[nz][7],
                &abf[nz][8]) != -1) {nz++;}
  fclose(fp);

  nz=0;
  fp = fopen("ANK","r");
  while (fscanf(fp,"%d %d %f %f %f %f %f %f %f %f %f",
                &zugnr[nz],
                &zuglin[nz],
                &ank[nz][0],
                &ank[nz][1],
                &ank[nz][2],
                &ank[nz][3],
                &ank[nz][4],
                &ank[nz][5],
                &ank[nz][6],
                &ank[nz][7],
                &ank[nz][8]) != -1) {nz++;}
  fclose(fp);

  /* Eingaben zur Kontrolle ausgeben
  while (nz != 999) {
  scanf("%d",&nz);
  lin=zuglin[nz];
  printf("Zug %d, Linie %d\n", zugnr[nz], lin);
    
  no=0;
  while (no < 9) {
    printf("In Ort %.2s an um %f Uhr\n",ortsnam[lin][no],ank[nz][no]);
    printf("In Ort %.2s ab um %f Uhr\n",ortsnam[lin][no],abf[nz][no]);
    no++;
    }
  }
  */

  /* Minuten in Kommastellen umwandeln */
  /* primitiv, weil ich mit modf() nicht klarkomme */
  for (nz=0; nz<ZUGANZ; nz++) {
    for (no=0; no<=8; no++)  {
      tim = abf[nz][no];
      hrs=0;
      while (tim >= hrs) {hrs++;};
      hrs--;
      min=tim-hrs;
      if (min>0) abf[nz][no] = (min/60)*100 + hrs;

      tim = ank[nz][no];
      hrs=0;
      while (tim >= hrs) {hrs++;};
      hrs--;
      min=tim-hrs;
      if (min>0) ank[nz][no] = (min/60)*100 + hrs;
    }
  }

  /* Jetzt kommt Graphik  */

  GPOPPH ("        ",0);         /* open graPHIGS               */
  GPOPWS (wsid,"*","X       ");  /* open a workstation          */
 
  GPOPST(strid);         /* open structure                      */
  GPEF  (2);             /* set edge on                         */
  GPIS  (2);             /* set interior style solid            */
  GPECI (11);             /* set edge color                      */
  GPICI (3);             /* set interior color                  */
  GPPLCI (11);            /* set color                  */

      lin=1;
      while (lin<=6) {
        no=0;
        while (no<ortanz[lin]) {
          pts[2*no] = xkoor[lin][no];
          pts[2*no+1] = ykoor[lin][no];;
          ann[0] = xkoor[lin][no];
          ann[1] = ykoor[lin][no];
     /*   GPAN2(ann,2,ortsnam[lin][no]);  */
          no++;
        }
   /*   GPPLCI (zugcol[lin]);  */    /*  set color              */
        GPPL2 (ortanz[lin],2,pts);
        lin++;
      }

  GPINLB(1);             /* insert label 1                      */
  GPINLB(2);             /* insert label 2                      */
  GPCLST();              /* close structure                     */

  GPARV (wsid,viewid,strid,1.0);   /* link root to view         */
  GPUPWS(wsid,2);                  /* update workstation        */
  GPCHMO(wsid,2,3,2);              /* choice: event mode        */
  GPLCMO(wsid,1,2,2);              /* locator: sample mode      */
 

  do {                             /* loop until mouse hit      */
    GPSMLC(wsid,1,&lcview,lcpos);  /* get the mouse position    */
    if (lcpos[0] != oldpos[0] ||
        lcpos[1] != oldpos[1])
    {
      diffy = lcpos[1] - oldpos[1];   
      oldpos[0] = lcpos[0];   
      oldpos[1] = lcpos[1];   

      if (t>=24) t=0;         
      t=t+0.07;                
      if (diffy < 0) diffy=-diffy;
  /*  t=t+diffy*100;  */
      printf("%.2f Uhr\n", t);    

      /* Position bestimmen */
      for (nz=0; nz<ZUGANZ; nz++) {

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

      x = xkoor[lin][fr] + (xkoor[lin][to]-xkoor[lin][fr]) *prz/100;
      y = ykoor[lin][fr] + (ykoor[lin][to]-ykoor[lin][fr]) *prz/100;

  /*  printf("Um %f Uhr hat er die Koordinaten %f und %f\n", t, x, y); */

      pts[2*nz] = x;
      pts[2*nz+1] = y;
      };
      ptsptr=0;
      GPOPST(strid);               /* open structure for edit   */
      GPDELB(1,2);                 /* delete between labels     */
      lin=0;
      while (lin<=LINANZ) {
        GPPMCI (zugcol[lin]);   /* set color                  */
        GPPM2 (zuganz[lin],2,&pts[ptsptr]);
        ptsptr=ptsptr+2*zuganz[lin];   /* naechste Zuglinie    */
        lin++;
      }
      GPCLST();                    /* close structure           */
      GPUPWS(wsid,2);              /* update workstation        */
    }
    GPAWEV(0.0,&major,&class,&minor);  /* check for any events  */
  } while (class != 4);
  GPCLPH();                        /* close graPHIGS            */
}
