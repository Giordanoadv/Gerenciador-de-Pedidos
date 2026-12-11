"""Gera PDF do relatório editável. Requer: pip install reportlab svglib."""
from pathlib import Path
import argparse,re,html,textwrap
from reportlab.platypus import BaseDocTemplate,PageTemplate,Frame,Paragraph,Spacer,PageBreak,NextPageTemplate,Table,TableStyle,Preformatted
from reportlab.lib.styles import ParagraphStyle
from reportlab.lib import colors
from reportlab.lib.pagesizes import A4,landscape
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from svglib.svglib import svg2rlg

ROOT=Path(__file__).resolve().parents[1]
NAVY=colors.HexColor('#15374B');TEAL=colors.HexColor('#117B76');LIGHT=colors.HexColor('#F0F5F7');INK=colors.HexColor('#243E4E')

def font_setup():
    candidates=[Path('/usr/share/fonts/truetype/dejavu'),Path('/Library/Fonts'),Path('C:/Windows/Fonts')]
    for base in candidates:
        regular=base/'DejaVuSans.ttf';bold=base/'DejaVuSans-Bold.ttf'
        if regular.exists() and bold.exists():
            pdfmetrics.registerFont(TTFont('Body',str(regular)));pdfmetrics.registerFont(TTFont('BodyBold',str(bold)))
            pdfmetrics.registerFontFamily('Body',normal='Body',bold='BodyBold',italic='Body',boldItalic='BodyBold')
            return 'Body','BodyBold'
    return 'Helvetica','Helvetica-Bold'

def build(dest):
    normal,bold=font_setup()
    styles={
        'body':ParagraphStyle('Body',fontName=normal,fontSize=9.6,leading=14.1,textColor=INK,spaceAfter=8),
        'h2':ParagraphStyle('H2',fontName=bold,fontSize=16,leading=21,textColor=NAVY,spaceBefore=5,spaceAfter=12,keepWithNext=True),
        'h3':ParagraphStyle('H3',fontName=bold,fontSize=11.3,leading=16,textColor=TEAL,spaceBefore=10,spaceAfter=7,keepWithNext=True),
        'cell':ParagraphStyle('Cell',fontName=normal,fontSize=8.6,leading=12,textColor=INK),
        'head':ParagraphStyle('Head',fontName=bold,fontSize=8.6,leading=12,textColor=colors.white),
        'code':ParagraphStyle('Code',fontName='Courier',fontSize=7.2,leading=9.4,textColor=INK,backColor=LIGHT,spaceBefore=6,spaceAfter=10,borderPadding=8),
        'caption':ParagraphStyle('Caption',fontName=normal,fontSize=8,leading=11,textColor=colors.HexColor('#5B7280'),spaceBefore=5,spaceAfter=12),
    }
    def inline(s):
        s=html.escape(s)
        s=re.sub(r'\*\*(.*?)\*\*',r'<b>\1</b>',s)
        s=re.sub(r'`([^`]+)`',r'<font name="Courier">\1</font>',s)
        s=re.sub(r'\[([^]]+)\]\(([^)]+)\)',r'\1',s)
        return s
    def para(s,style='body'):return Paragraph(inline(s),styles[style])
    def background(canvas,doc):
        w,h=canvas._pagesize
        if doc.page>1:
            canvas.setFillColor(TEAL);canvas.rect(42,h-40,22,3,fill=1,stroke=0)
            canvas.setFont(bold,8);canvas.setFillColor(NAVY);canvas.drawString(73,h-39,'GESTÃO DE INVESTIMENTOS E CONTATOS')
            canvas.setFont(normal,7.5);canvas.drawRightString(w-42,h-39,'Modelagem de Dados e UML')
        else:
            canvas.setFillColor(NAVY);canvas.rect(0,h-30,w,30,fill=1,stroke=0)
            canvas.setFillColor(TEAL);canvas.rect(42,h-92,50,4,fill=1,stroke=0)
        canvas.setStrokeColor(colors.HexColor('#D5E0E5'));canvas.line(42,38,w-42,38)
        canvas.setFillColor(colors.HexColor('#526C7B'));canvas.setFont(normal,7)
        canvas.drawString(42,25,'Giordano Bruno Carvalho Alencar | Ciência da Computação | Dezembro de 2026')
        canvas.drawRightString(w-42,25,str(doc.page))
    doc=BaseDocTemplate(str(dest),pagesize=A4,title='Projeto Integrador - Gestão de Investimentos e Contatos',author='Giordano Bruno Carvalho Alencar',leftMargin=42,rightMargin=42,topMargin=58,bottomMargin=48)
    for name,size in [('portrait',A4),('landscape',landscape(A4))]:
        w,h=size
        doc.addPageTemplates(PageTemplate(id=name,frames=[Frame(42,48,w-84,h-106,id=name,leftPadding=0,rightPadding=0,topPadding=0,bottomPadding=0)],onPage=background,pagesize=size))
    story=[Spacer(1,65)]
    story.append(Paragraph('PROJETO INTEGRADOR / FASE 2',ParagraphStyle('Tag',fontName=bold,fontSize=10,leading=16,textColor=TEAL,spaceAfter=22)))
    story.append(Paragraph('Gestão de<br/>Investimentos<br/>e Contatos',ParagraphStyle('Title',fontName=bold,fontSize=35,leading=43,textColor=NAVY,spaceAfter=24)))
    story.append(Paragraph('Modelagem de Dados e UML',ParagraphStyle('Sub',fontName=normal,fontSize=17,leading=24,textColor=INK,spaceAfter=40)))
    story.append(Paragraph('Giordano Bruno Carvalho Alencar',ParagraphStyle('Author',fontName=bold,fontSize=14,leading=20,textColor=NAVY,spaceAfter=8)))
    for s in ['Ciência da Computação | Gran Faculdade','Adaptação do projeto de estudo Gerenciador de Pedidos','São José de Ribamar/MA | 11 de dezembro de 2026']:
        story.append(para(s))
    story.append(Spacer(1,25));story.append(para('Relatório técnico acompanhado de código Java, SQL, diagramas editáveis e verificações automatizadas. Elaborado a partir do gabarito da Fase 2 disponibilizado pelo discente.'))
    story.append(PageBreak())
    text=(ROOT/'docs/relatorio.md').read_text(encoding='utf-8').split('<!-- pagebreak -->',1)[1]
    lines=text.splitlines();i=0;pagewidth=A4[0]-84
    while i<len(lines):
        line=lines[i].strip()
        if not line:i+=1;continue
        if line=='<!-- pagebreak -->':story.append(PageBreak());i+=1;continue
        if line in ['<!-- landscape -->','<!-- portrait -->']:
            mode='landscape' if 'landscape' in line else 'portrait'
            story.extend([NextPageTemplate(mode),PageBreak()]);pagewidth=(landscape(A4) if mode=='landscape' else A4)[0]-84;i+=1;continue
        if line.startswith('### '):story.append(para(line[4:],'h3'));i+=1;continue
        if line.startswith('## '):story.append(para(line[3:],'h2'));i+=1;continue
        if line.startswith('```'):
            code=[];i+=1
            while i<len(lines) and not lines[i].startswith('```'):code.append(lines[i]);i+=1
            wrapped=[]
            for row in code:
                wrapped.extend(textwrap.wrap(row,width=int(pagewidth/4.5)-2,replace_whitespace=False,drop_whitespace=False,subsequent_indent='    ') or [''])
            story.append(Preformatted('\n'.join(wrapped),styles['code']));i+=1;continue
        m=re.match(r'!\[([^]]+)\]\(([^)]+)\)',line)
        if m:
            figure=svg2rlg(str(ROOT/'docs'/m.group(2)))
            maxheight=375 if pagewidth>600 else 535
            ratio=min(pagewidth/figure.width,maxheight/figure.height)
            figure.scale(ratio,ratio);figure.width*=ratio;figure.height*=ratio
            story.append(figure);story.append(para(m.group(1),'caption'));i+=1;continue
        if line.startswith('|'):
            rows=[]
            while i<len(lines) and lines[i].strip().startswith('|'):
                fields=[s.strip() for s in lines[i].strip().strip('|').split('|')]
                if not all(re.fullmatch(r'[: -]+',s) for s in fields):rows.append(fields)
                i+=1
            n=len(rows[0]);weights={2:[.31,.69],3:[.29,.28,.43],4:[.25,.22,.13,.40]}.get(n,[1/n]*n)
            if n==2 and rows[0][0]=='Código':weights=[.14,.86]
            dictionary=n==3 and rows[0][:2]==['Campo','Tipo']
            if dictionary:weights=[.25,.26,.49]
            content=[[para(x,'head' if j==0 else 'cell') for x in row] for j,row in enumerate(rows)]
            table=Table(content,colWidths=[pagewidth*w for w in weights],repeatRows=1,hAlign='LEFT')
            table.setStyle(TableStyle([('BACKGROUND',(0,0),(-1,0),NAVY),('ROWBACKGROUNDS',(0,1),(-1,-1),[colors.white,LIGHT]),('VALIGN',(0,0),(-1,-1),'TOP'),('LEFTPADDING',(0,0),(-1,-1),7),('RIGHTPADDING',(0,0),(-1,-1),7),('TOPPADDING',(0,0),(-1,-1),6),('BOTTOMPADDING',(0,0),(-1,-1),6),('LINEBELOW',(0,0),(-1,0),.7,TEAL),('LINEBELOW',(0,1),(-1,-1),.3,colors.HexColor('#DCE6EA'))]))
            if dictionary:table.setStyle(TableStyle([('TOPPADDING',(0,0),(-1,-1),4),('BOTTOMPADDING',(0,0),(-1,-1),4)]))
            story.append(table);story.append(Spacer(1,12));continue
        para_lines=[line];i+=1
        while i<len(lines) and lines[i].strip() and not lines[i].startswith(('##','|','```','![','<!--')):
            para_lines.append(lines[i].strip());i+=1
        story.append(para(' '.join(para_lines)))
    dest.parent.mkdir(parents=True,exist_ok=True);doc.build(story)

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('--output',type=Path,default=ROOT/'output/Projeto_Integrador_Investimentos.pdf');args=p.parse_args();build(args.output);print(args.output)
