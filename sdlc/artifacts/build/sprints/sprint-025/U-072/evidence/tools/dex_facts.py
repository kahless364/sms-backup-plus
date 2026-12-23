"""U-072, row D8 (ruling 166): every fact about the dex files and the baseline profile of the APKs at compileSdk 35 (I0) and 37 (I1).
Reads only; prints to standard output; writes two dex copies to <temp folder>. Made for these four APKs (it names classes22.dex and Luc0;).
usage (from the repository root): python -I -X utf8 dex_facts.py <I0 debug apk> <I1 debug apk> <I0 release apk> <I1 release apk>
       <I0 mapping.txt> <I1 mapping.txt> <SDK folder> <javap> <temp folder>
Section A5 and the "text profile" lines of B5 read app/build as the last Gradle run left it: without a release build in it the text profile
lines are missing. The output went through U-063's sanitize.py to become I1-dexwhy-facts.txt. Each dex file is read completely and every index is
compared by the name it stands for; an opcode the reader does not know ends it with an error."""
import sys,re,zipfile,struct,zlib,hashlib,os,subprocess,collections
import xml.etree.ElementTree as ET
sys.stdout.reconfigure(newline='\n')
if len(sys.argv)!=10: sys.exit(__doc__)
APK={('I0','debug'):sys.argv[1],('I1','debug'):sys.argv[2],('I0','release'):sys.argv[3],('I1','release'):sys.argv[4]}; MAPPING={'I0':sys.argv[5],'I1':sys.argv[6]}; SDK,JAVAP,TMP=sys.argv[7:10]; C=collections.Counter
LEN={}
def L(a,b,n):
    for i in range(a,b+1): LEN[i]=n
L(0,1,1);LEN[2]=2;LEN[3]=3;LEN[4]=1;LEN[5]=2;LEN[6]=3;LEN[7]=1;LEN[8]=2;LEN[9]=3;L(0xa,0x12,1);LEN[0x13]=2;LEN[0x14]=3;LEN[0x15]=2;LEN[0x16]=2;LEN[0x17]=3;LEN[0x18]=5;LEN[0x19]=2;LEN[0x1a]=2;LEN[0x1b]=3
LEN[0x1c]=2;L(0x1d,0x1e,1);LEN[0x1f]=2;LEN[0x20]=2;LEN[0x21]=1;L(0x22,0x23,2);L(0x24,0x26,3);L(0x27,0x28,1);LEN[0x29]=2;L(0x2a,0x2c,3);L(0x2d,0x3d,2);L(0x3e,0x43,1);L(0x44,0x6d,2);L(0x6e,0x72,3);LEN[0x73]=1;L(0x74,0x78,3);L(0x79,0x8f,1);L(0x90,0xaf,2);L(0xb0,0xcf,1);L(0xd0,0xe2,2);L(0xe3,0xf9,1);L(0xfa,0xfb,4);L(0xfc,0xfd,3);L(0xfe,0xff,2)
KIND={0x1a:'s',0x1b:'S',0x1c:'t',0x1f:'t',0x20:'t',0x22:'t',0x23:'t',0x24:'t',0x25:'t'}
for i in range(0x52,0x6e): KIND[i]='f'
for i in list(range(0x6e,0x73))+list(range(0x74,0x79)): KIND[i]='m'
class Dex:
    def __init__(s,d):
        s.d=d; u4=s.u4; s.checksum=u4(8)
        h=dict(zip(['strings','types','protos','fields','methods','classes'],[(u4(o),u4(o+4)) for o in range(56,104,8)])); s.h=h
        s.str=[s.text(u4(h['strings'][1]+4*i)) for i in range(h['strings'][0])]
        s.ty=[s.str[u4(h['types'][1]+4*i)] for i in range(h['types'][0])]
        s.pr=[]
        for i in range(h['protos'][0]):
            o=h['protos'][1]+12*i; s.pr.append('('+''.join(s.tl(u4(o+8)))+')'+s.ty[u4(o+4)])
        s.fi=[]; 
        for i in range(h['fields'][0]):
            o=h['fields'][1]+8*i; s.fi.append(f'{s.ty[s.u2(o)]}->{s.str[u4(o+4)]}:{s.ty[s.u2(o+2)]}')
        s.me=[]
        for i in range(h['methods'][0]):
            o=h['methods'][1]+8*i; s.me.append(f'{s.ty[s.u2(o)]}->{s.str[u4(o+4)]}{s.pr[s.u2(o+2)]}')
        m=u4(52); s.map={s.u2(m+4+12*i):u4(m+8+12*i) for i in range(u4(m))}
        s.payloads=0; s.cls={}
        for i in range(h['classes'][0]): s.clas(h['classes'][1]+32*i)
    def u4(s,o): return int.from_bytes(s.d[o:o+4],'little')
    def u2(s,o): return int.from_bytes(s.d[o:o+2],'little')
    def ul(s,o):
        r=n=0
        while 1:
            b=s.d[o]; o+=1; r|=(b&127)<<n; n+=7
            if b<128: return r,o
    def sl(s,o):
        r=n=0
        while 1:
            b=s.d[o]; o+=1; r|=(b&127)<<n; n+=7
            if b<128: return (r-(1<<n) if b&64 else r),o
    def text(s,o): _,o=s.ul(o); return s.d[o:s.d.index(b'\0',o)].replace(b'\xc0\x80',b'\0').decode('utf-8','surrogatepass')
    def tl(s,o): return [s.ty[s.u2(o+4+2*k)] for k in range(s.u4(o))] if o else []
    def val(s,o):
        b=s.d[o]; o+=1; k,a=b&31,b>>5
        if k==0x1c: return s.arr(o)
        if k==0x1d: return s.ann(o)
        if k in(0x1e,0x1f): return (k,a),o
        r=s.d[o:o+a+1]; o+=a+1; i=int.from_bytes(r,'little')
        t={0x17:s.str,0x18:s.ty,0x19:s.fi,0x1b:s.fi,0x1a:s.me,0x15:s.pr}.get(k)
        return ((k,t[i]) if t else (k,r.hex())),o
    def arr(s,o):
        n,o=s.ul(o); v=[]
        for _ in range(n): x,o=s.val(o); v.append(x)
        return tuple(v),o
    def ann(s,o):
        t,o=s.ul(o); n,o=s.ul(o); v=[s.ty[t]]
        for _ in range(n): k,o=s.ul(o); x,o=s.val(o); v.append((s.str[k],x))
        return tuple(v),o
    def aset(s,o): 
        return tuple((s.d[p],s.ann(p+1)[0]) for p in (s.u4(o+4+4*i) for i in range(s.u4(o)))) if o else ()
    def dbg(s,o):
        if not o: return ()
        l,o=s.ul(o); n,o=s.ul(o); v=[l]; nm=lambda i,t: t[i-1] if i else None
        for _ in range(n): x,o=s.ul(o); v.append(nm(x,s.str))
        while 1:
            b=s.d[o]; o+=1; v.append(b)
            if b==0: return tuple(v)
            if b in(1,5,6): x,o=s.ul(o); v.append(x)
            elif b==2: x,o=s.sl(o); v.append(x)
            elif b in(3,4):
                x,o=s.ul(o); v.append(x); x,o=s.ul(o); v.append(nm(x,s.str)); x,o=s.ul(o); v.append(nm(x,s.ty))
                if b==4: x,o=s.ul(o); v.append(nm(x,s.str))
            elif b==9: x,o=s.ul(o); v.append(nm(x,s.str))
    def code(s,o):
        if not o: return None
        u2=s.u2; regs=(u2(o),u2(o+2),u2(o+4)); tn=u2(o+6); n=s.u4(o+12); b=o+16; p=0; ins=[]; pay=[]
        while p<n:
            q=b+2*p; w=u2(q); op=w&255
            if w in(0x100,0x200,0x300):
                z=u2(q+2); ln={0x100:4+2*z,0x200:2+4*z,0x300:4+(u2(q+2)*s.u4(q+4)+1)//2}[w]; pay.append((p,s.d[q:q+2*ln].hex())); s.payloads+=1
            else:
                ln=LEN[op]; k=KIND.get(op); un=[u2(q+2*j) for j in range(ln)]
                if op>=0xfa: raise Exception('opcode %x'%op)
                if k:
                    i=un[1]|(un[2]<<16 if k=='S' else 0); sym={'s':s.str,'S':s.str,'t':s.ty,'f':s.fi,'m':s.me}[k][i]
                    ins.append((p,un[0],sym)+tuple(un[3 if k=='S' else 2:]))
                else: ins.append((p,)+tuple(un))
            p+=ln
        assert p==n; t=b+2*n+(2*(n&1) if tn else 0); tries=[]
        if tn:
            hb=t+8*tn
            for i in range(tn):
                a,c,ho=s.u4(t+8*i),u2(t+8*i+4),u2(t+8*i+6); q=hb+ho; z,q=s.sl(q); hs=[]
                for _ in range(abs(z)): x,q=s.ul(q); y,q=s.ul(q); hs.append((s.ty[x],y))
                if z<=0: y,q=s.ul(q); hs.append(('*',y))
                tries.append((a,c,tuple(hs)))
        return dict(regs=regs,ins=tuple(ins),pay=tuple(pay),tries=tuple(tries),dbg=s.dbg(s.u4(o+8)))
    def clas(s,o):
        n=lambda i,t: t[i] if i!=0xffffffff else None
        v=[s.u4(o+4*i) for i in range(8)]; c=dict(flags=v[1],sup=n(v[2],s.ty),ifs=tuple(s.tl(v[3])),src=n(v[4],s.str),static=s.arr(v[7])[0] if v[7] else (),sf={},inf={},m={},ann=())
        if v[5]:
            a=v[5]; f,m,p=s.u4(a+4),s.u4(a+8),s.u4(a+12); q=a+16; r=[('class',s.aset(s.u4(a)))]
            for i in range(f): r.append((s.fi[s.u4(q)],s.aset(s.u4(q+4)))); q+=8
            for i in range(m): r.append((s.me[s.u4(q)],s.aset(s.u4(q+4)))); q+=8
            for i in range(p):
                x=s.u4(q+4); r.append((s.me[s.u4(q)],'params',tuple(s.aset(s.u4(x+4+4*j)) for j in range(s.u4(x))))); q+=8
            c['ann']=tuple(r)
        if v[6]:
            q=v[6]; z=[]
            for _ in range(4): x,q=s.ul(q); z.append(x)
            for k,cnt in(('sf',z[0]),('inf',z[1])):
                i=0
                for _ in range(cnt): x,q=s.ul(q); f,q=s.ul(q); i+=x; c[k][s.fi[i]]=f
            for cnt in z[2:]:
                i=0
                for _ in range(cnt): x,q=s.ul(q); f,q=s.ul(q); a,q=s.ul(q); i+=x; c['m'][s.me[i]]=(f,s.code(a))
        s.cls[s.ty[v[0]]]=c
def dexes(k,a):
    z=zipfile.ZipFile(APK[k,a]); return {n:z.read(n) for n in sorted((n for n in z.namelist() if re.fullmatch(r'classes\d*\.dex',n)),key=lambda n:(len(n),n))}
OPN={0x22:'new-instance',0x70:'invoke-direct',0x27:'throw',0x0e:'return-void'}
api={}
for c in ET.parse(f'{SDK}/platforms/android-37.0/data/api-versions.xml').getroot().findall('class'): api[c.get('name')]=c
since=lambda n:(api[n].get('since') or '1 (no attribute)') if n in api else None
num=lambda v: float(v.split(' ')[0]) if v else None
P=print
raw={(k,a):dexes(k,a) for k in('I0','I1') for a in('debug','release')}
D={(k,n):Dex(b) for k in('I0','I1') for n,b in raw[k,'debug'].items()}
o,n=D['I0','classes22.dex'].cls,D['I1','classes22.dex'].cls; new=sorted(set(n)-set(o))
flat=lambda c,x: re.sub(re.escape(c),'<self>',repr(x))
def body(c,x): return tuple(sorted((k.replace(c,'<self>'),f,flat(c,{q:v for q,v in (cd or {}).items() if q!='dbg'}) if cd else None) for k,(f,cd) in x['m'].items()))
P('A1 shapes of classes22.dex'); P(f'classes: 35={len(o)} 37={len(n)} new={len(new)} gone={len(set(o)-set(n))}')
def show(b):
    r=[]
    for name,f,cd in b: r.append(f'{name} flags=0x{f:x} code={cd}')
    return r
inner=lambda c,x:(len(x['sf']),len(x['inf']),len(x['static']),bool(x['ann']),body(c,x))
G=collections.defaultdict(lambda:[[],[],[]])
for c,x in n.items(): G[inner(c,x)][1 if c in new else 0].append(c)
for c,x in o.items(): G[inner(c,x)][2].append(c)
for i,(g,v) in enumerate(sorted(G.items(),key=lambda t:-len(t[1][0])-len(t[1][1])),1):
    P(f'body shape {i}: at37 old={len(v[0])} new={len(v[1])}; at35={len(v[2])}; static-fields={g[0]} instance-fields={g[1]} static-values={g[2]} annotations={g[3]} methods={len(g[4])}')
    if len(v[0])+len(v[1])<20: P('   classes: '+' '.join(sorted(v[0]+v[1])))
    if len(g[4])<4: [P('   ',l[:600]) for l in show(g[4])]
    else: P('    methods: '+' '.join(m[0].replace('<self>->','') for m in g[4]))
hd=C(); 
for c,x in n.items(): hd[('new' if c in new else 'old',hex(x['flags']),'synthetic' if x['flags']&0x1000 else 'NOT-synthetic')]+=1
P('class access flags at 37 (0x1 public, 0x10 final, 0x200 interface, 0x400 abstract, 0x1000 synthetic):'); [P('  ',v,*k) for k,v in sorted(hd.items())]
P('not synthetic:',' '.join(sorted(c for c,x in n.items() if not x['flags']&0x1000)) or 'none')
full=C((inner(c,x),x['flags'],x['sup'],x['ifs']) for c,x in n.items()); P('distinct full shapes at 37 (body, flags, superclass, interfaces):',len(full),'; among the new:',len({(inner(c,n[c]),n[c]['flags'],n[c]['sup'],n[c]['ifs']) for c in new}))
P('superclasses of the new:'); [P('  ',v,k) for k,v in C(n[c]['sup'] for c in new).most_common()]
P('interfaces of the new:'); [P('  ',v,k) for k,v in C(i for c in new for i in n[c]['ifs']).most_common()]
P('A2 old classes:'); bad=[c for c in o if c not in n or o[c]!=n[c]]; P(f'  35 classes found at 37 with identical flags, superclass, interfaces, fields, static values, annotations, methods, instructions, tries and debug data: {len(o)-len(bad)} of {len(o)}; exceptions: {bad}')
P('A3 the two references')
for t in('Landroid/text/style/TtsSpan$SemioticClassBuilder;','Ljava/security/spec/NamedParameterSpec;'):
    P(' ',t,'since',since(t[1:-1]))
    for k,d in D.items():
        for c,x in d.cls.items():
            if x['sup']==t: P(f'    {k[0]} {k[1]} superclass of {c}')
            if t in x['ifs']: P(f'    {k[0]} {k[1]} interface of {c}')
            for m,(f,cd) in x['m'].items():
                if t in m or cd and t in repr(cd): P(f'    {k[0]} {k[1]} in method or instruction {m}')
own={k:set().union(*(d.cls for (q,_),d in D.items() if q==k)) for k in('I0','I1')}
for k,cs,w in(('I0',o,'716 at 35'),('I1',{c:n[c] for c in new},'111 new at 37')):
    r=[(c,t,('superclass' if t==x['sup'] else 'interface')) for c,x in cs.items() for t in (x['sup'],)+x['ifs'] if t not in own[k]]
    unk=sorted({t for _,t,_ in r if since(t[1:-1]) is None}); hi=sorted(((c,t,w2) for c,t,w2 in r if num(since(t[1:-1])) and num(since(t[1:-1]))>24),key=lambda q:q[1])
    P(f'  {w} ({len(cs)} classes read): classes naming an outside superclass or interface above API 24: {len({c for c,_,_ in hi})}; distinct such names {len({t for _,t,_ in hi})}; names not in the data: {unk}')
    for c,t,w2 in (hi if k=='I1' else hi[::max(1,len(hi)//5)][:5]): P(f'    {c} (since {since(c[1:-1])}) {w2} {t} since {since(t[1:-1])}')
P('A4 type references to the 111 names from other dex files')
eq=[a for a in raw['I0','debug'] if raw['I0','debug'][a]==raw['I1','debug'].get(a)]; P('  byte-equal other dex files:',len(eq),'of',len(raw['I1','debug'])-1)
for d in D.values(): d.tyset=set(d.ty)
hit={k:{c:[a for (q,a),d in D.items() if q==k and a!='classes22.dex' and c in d.tyset] for c in new} for k in('I0','I1')}
P('  names in type ids of another dex:',{k:sum(bool(v) for v in h.values()) for k,h in hit.items()},'in none:',{k:sum(not v for v in h.values()) for k,h in hit.items()},'same at 35 and 37:',hit['I0']==hit['I1'])
allold=sorted(set(o)); P('  for comparison, the 716 old names in type ids of another dex:',sum(any(c in d.tyset for (q,a),d in D.items() if q=='I1' and a!='classes22.dex') for c in allold))
for c in [c for c in new if hit['I1'][c]][:8]:
    for (q,a),d in D.items():
        if q=='I1' and a!='classes22.dex' and c in d.tyset:
            for cc,x in d.cls.items():
                for m,(f,cd) in x['m'].items():
                    if c in m or cd and c in repr(cd): P(f'    {c} <- {a} {m}')
P('  type ids of classes22.dex itself naming a new class beyond its own definition:',[c for c in new if any(c in repr((x['sup'],x['ifs'],x['m'])) for cc,x in n.items() if cc!=c)])
P('A6 since values of the 111:',dict(C(str(since(c[1:-1])) for c in new)))
P('  not above 35:',[(c,since(c[1:-1])) for c in new if not(num(since(c[1:-1])) or 0)>35]); P('  716 old:',dict(sorted(C(str(since(c[1:-1])) for c in o).items(),key=lambda t:t[0])))
for c in new: P(f'  {since(c[1:-1])} flags=0x{n[c]["flags"]:x} super={n[c]["sup"]} {c}')
P('B release classes.dex'); a,b=(Dex(raw[k,'release']['classes.dex']) for k in('I0','I1')); T='Luc0;'
for k in a.h: P(f'  B3 {k}: {a.h[k][0]} -> {b.h[k][0]} ({b.h[k][0]-a.h[k][0]:+d})')
P('  B3 file size',len(a.d),'->',len(b.d),'; header adler32 %08x -> %08x; map section counts'%(a.checksum,b.checksum)); P('    ',{hex(t):(a.map.get(t),b.map.get(t)) for t in sorted(set(a.map)|set(b.map)) if a.map.get(t)!=b.map.get(t)} or 'all equal')
P('  B3 classes gone/new',len(set(a.cls)-set(b.cls)),len(set(b.cls)-set(a.cls)))
for w,g in(('fields',lambda x:{**x['sf'],**x['inf']}),('methods',lambda x:x['m'])):
    x,y=({q for c in d.cls.values() for q in g(c)} for d in(a,b)); P(f'  B3 defined {w}: {len(x)} -> {len(y)}, gone {len(x-y)}, new {len(y-x)}')
dm=C(); 
for c in a.cls:
    x,y=a.cls[c],b.cls[c]
    for k in('flags','sup','ifs','src','static','sf','inf','ann'):
        if x[k]!=y[k]: dm[k]+=1; P('  DIFF',k,c)
    for m in x['m']:
        p,q=x['m'][m],y['m'][m]
        if p[0]!=q[0]: P('  DIFF access',m)
        if p[1] and q[1]:
            for k in p[1]:
                if p[1][k]!=q[1][k]: dm['method-'+k]+=1; P('  DIFF',k,m)
        elif p[1]!=q[1]: P('  DIFF code presence',m)
P('  B3/B4 differing items over all classes and methods:',dict(dm)); P('  B4 classes with static values',sum(bool(c['static']) for c in a.cls.values()),'static values',sum(len(c['static']) for c in a.cls.values()),'; payload tables (array, switch)',a.payloads,b.payloads)
for w in('str','ty','pr','fi','me'):
    x,y=C(getattr(a,w)),C(getattr(b,w)); P(f'  B4 table {w}: {sum(x.values())} -> {sum(y.values())}, gone {sorted((x-y))}, new {sorted((y-x))}')
P('B1 full listing (dexdump) of uc0.<init>')
def lst(k):
    p=f'{TMP}/{k}-rel.dex'; open(p,'wb').write(raw[k,'release']['classes.dex']); t=subprocess.run([f'{SDK}/build-tools/36.0.0/dexdump','-d',p],capture_output=True).stdout.decode('utf-8','replace').splitlines()
    i=next(i for i,l in enumerate(t) if l.strip()=="Class descriptor  : 'Luc0;'"); i=next(j for j in range(i,len(t)) if '|[' in t[j] and '<init>' in t[j]); r=[]
    for l in t[i+1:]:
        m=re.match(r'[0-9a-f]+: .*\|([0-9a-f]{4}: .*)',l)
        if m: r.append(re.sub(r' // (method|string|field|type)@[0-9a-f]+','',m[1]))
        elif 'positions' in l or r and not l.strip(): break
        else: r.append(l.rstrip())
    return r
x,y=lst('I0'),lst('I1'); P('  lines',len(x),len(y))
for p,q in zip(x,y): P('  ' if p==q else '35',p); (p!=q) and P('37',q)
P('B2 since'); 
for c in('android/util/AttributeSet','android/content/res/XmlResourceParser','org/xmlpull/v1/XmlPullParser'):
    e=api[c]; P(' ',c,'since',e.get('since'),'implements',[(i.get('name'),i.get('since') or 'as the class') for i in e.findall('implements')])
    for m in e.findall('method'):
        if m.get('name') in('getAttributeCount()I','getAttributeValue(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;'): P('    ',m.get('name'),'since',m.get('since') or 'as the class')
for l in('29','35','37.0'):
    for c in('android.content.res.XmlResourceParser','android.util.AttributeSet'):
        r=subprocess.run([JAVAP,'-cp',f'{SDK}/platforms/android-{l}/android.jar',c],capture_output=True).stdout.decode().splitlines(); P(f'  javap {l}:'); [P('    ',z) for z in r[1:]]
P('B5 baseline.prof')
def prof(k,dx):
    z=zipfile.ZipFile(APK[k,'release']); f=z.read('assets/dexopt/baseline.prof'); u=lambda b,o,n:int.from_bytes(b[o:o+n],'little')
    P(f'  {k} size {len(f)} magic {f[:4]!r} version {f[4:8]!r} dex-files {f[8]} uncompressed {u(f,9,4)} compressed {u(f,13,4)} rest {len(f)-17}')
    b=zlib.decompress(f[17:]); kl,cn,hr,cs,mn=u(b,0,2),u(b,2,2),u(b,4,4),u(b,8,4),u(b,12,4); q=16+kl
    P(f'    body {len(b)} key {b[16:q]!r} classes {cn} hot-region {hr} dex-checksum {cs:08x} method-ids {mn}; dex header adler32 {dx.checksum:08x}, zip crc32 {z.getinfo("classes.dex").CRC:08x}, dex method ids {len(dx.me)}')
    e=q+hr; i=0; hot=[]; cl=[]; ic=0
    while q<e: i+=u(b,q,2); ic+=u(b,q+2,2); assert u(b,q+2,2)==0; hot.append(dx.me[i]); q+=4
    i=0
    for _ in range(cn): i+=u(b,q,2); cl.append(dx.ty[i]); q+=2
    bm=b[q:]; need=(2*mn+7)//8; bit=lambda j: bm[j>>3]>>(j&7)&1
    st={dx.me[j] for j in range(mn) if bit(j)}; po={dx.me[j] for j in range(mn) if bit(j+mn)}
    P(f'    decoded: hot {len(hot)} classes {len(cl)} startup {len(st)} post-startup {len(po)} bitmap {len(bm)} bytes, needed {need}, left over {len(bm)-need}')
    return b,set(hot),set(cl),st,po,(16+kl,e,q)
x,y=prof('I0',a),prof('I1',b)
P('  resolved sets equal: hot',x[1]==y[1],'classes',x[2]==y[2],'startup',x[3]==y[3],'post-startup',x[4]==y[4]); P('  section starts (hot, classes, bitmap)',x[5],y[5])
df=[i for i in range(min(len(x[0]),len(y[0]))) if x[0][i]!=y[0][i]]; P('  differing bytes at equal positions',len(df),'length difference',len(y[0])-len(x[0]),'first',df[:12],'last',df[-3:]); P('  by section:',{w:sum(lo<=i<hi for i in df) for w,lo,hi in(('header',0,x[5][0]),('hot',x[5][0],x[5][1]),('classes',x[5][1],x[5][2]),('bitmap',x[5][2],10**9))})
for r in os.popen('find app/build/intermediates -name baseline-prof.txt').read().split(): 
    t=open(r,'rb').read(); P('  text profile',r[10:],'lines',t.count(b'\n'),'sha256',hashlib.sha256(t).hexdigest())
P('A5 producer of classes22.dex'); w=raw['I1','debug']['classes22.dex']
for r,_,fs in os.walk('app/build'):
    for f in fs:
        p=os.path.join(r,f)
        if os.path.getsize(p)==len(w) and zlib.crc32(open(p,'rb').read())==zlib.crc32(w): P('  equal:',p.replace('\\','/')[10:],'byte-equal',open(p,'rb').read()==w,'; beside it:',[q for q in os.listdir(r) if q!=f])
P('C dex entries')
for v in('debug','release'):
    x,y=raw['I0',v],raw['I1',v]; P(f'  {v}: {len(x)} -> {len(y)}, byte-equal {sum(x[q]==y.get(q) for q in x)}')
    for q in x: P(f'    {q} {len(x[q])} {zlib.crc32(x[q]):08x} -> {len(y[q])} {zlib.crc32(y[q]):08x} '+('equal' if x[q]==y[q] else 'CHANGED'))
P('A4b the 111 names as text in the string tables of the other 22 debug dex files (descriptor, dotted or slashed name)')
keys={c:(c[1:-1],c[1:-1].replace('/','.')) for c in new}; found=[]
for (q,a),d in D.items():
    if q=='I1' and a!='classes22.dex':
        for s in d.str:
            for c,(p1,p2) in keys.items():
                if p1 in s or p2 in s: found.append((c,a,s[:120]))
P('  found:',len(found)); [P('   ',f) for f in found]
P('B1 source lines (app/src/main/java/com/zegoggles/smssync/activity/PreferenceTitles.java) and the mapping of uc0.<init>')
[P(f'  {i:3} {l}') for i,l in enumerate(open('app/src/main/java/com/zegoggles/smssync/activity/PreferenceTitles.java',encoding='utf-8').read().splitlines(),1) if 24<=i<=48]
for k in('I0','I1'):
    t=open(MAPPING[k],encoding='utf-8').read().splitlines(); i=next(i for i,l in enumerate(t) if l.endswith(' -> uc0:')); P('  mapping',k); [P('   ',l.strip()) for l in t[i:i+12]]
P('Negative control of this comparison (copies in memory of the release dex at 35, one byte changed each)')
base=raw['I0','release']['classes.dex']; a=Dex(base)
class Rec(Dex):
    def clas(s,o):
        v=s.u4(o+28)
        if v and not hasattr(s,'svoff'):
            n,q=s.ul(v)
            for _ in range(n):
                if s.d[q]&31 in(0,2,3,4,6) and not hasattr(s,'svoff'): s.svoff=q+1
                _,q=s.val(q)
        Dex.clas(s,o)
r=Rec(base); pay=next(p[1] for c in a.cls.values() for f,cd in c['m'].values() if cd for p in cd['pay'] if p[1].startswith('0003')); po=base.index(bytes.fromhex(pay))+8
for w,off in(('static value',r.svoff),('array-data',po)):
    z=bytearray(base); z[off]^=1; t=Dex(bytes(z)); P(f'  {w}: classes reported different: {sum(t.cls[c]!=a.cls[c] for c in a.cls)}')
P('  unchanged copy: classes reported different:',sum(Dex(bytes(base)).cls[c]!=a.cls[c] for c in a.cls))
o,n=(D[k,'classes22.dex'].cls for k in('I0','I1')); ref=n['Landroid/app/TaskLocation;']; h=lambda x:(x['flags'],x['sup'],x['ifs'])
print('A1b class headers against Landroid/app/TaskLocation; (flags 0x1001, superclass Object, no interface); the body is the same for all named here')
for w,cs in(('new',[c for c in n if c not in o]),('old (platform-named)',[c for c in o if not c.startswith('Lcom/android/tools/r8/')])):
    d=[c for c in cs if h(n[c])!=h(ref)]; iface=[c for c in d if n[c]['flags']==0x1601 and n[c]['sup']=='Ljava/lang/Object;' and not n[c]['ifs']]
    print(f'  {w}: {len(cs)}; identical header {len(cs)-len(d)}; plain interface (0x1601, Object, no superinterface) {len(iface)}; other {len(d)-len(iface)}')
    for c in sorted(set(d)-set(iface)): print(f'    {c} flags=0x{n[c]["flags"]:x} superclass={n[c]["sup"]} interfaces={" ".join(n[c]["ifs"]) or "none"}')
    if w=='new': print('    plain interfaces: '+' '.join(sorted(iface)))
