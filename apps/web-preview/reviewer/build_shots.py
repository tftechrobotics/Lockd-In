import sys,glob,os,json,re,cv2
src,out,rnd=sys.argv[1],'/home/claude/reviewer/shots',int(sys.argv[2])
for f in glob.glob(out+'/*'): os.remove(f)
M={}
def small_shift(p,a):
    # True when this part is only a sliver further down than the last one.
    g=lambda x:cv2.cvtColor(cv2.resize(x,(270,600),interpolation=cv2.INTER_AREA),cv2.COLOR_BGR2GRAY)[150:510]
    P,A=g(p),g(a);H=P.shape[0]
    e=[float(cv2.absdiff(P[k:],A[:H-k]).mean()) for k in range(0,200)]
    k=min(range(200),key=e.__getitem__)
    return k<30 and e[k]<4
files=sorted(glob.glob(src+'/gallery/*.png'))+sorted(glob.glob('/tmp/web/*.png'))
prev=None
for f in files:
    i,t,n=re.match(r'(.+)\.(light|dark)\.(\d+)\.png',os.path.basename(f)).groups();n=int(n)
    a=cv2.imread(f);h,w=a.shape[:2]
    m=M.setdefault(i,{'w':w,'h':h})
    if n>1 and prev is not None and prev.shape==a.shape and (cv2.absdiff(prev,a).max(axis=2)>24).mean()<.004: continue
    if n>1 and prev is not None and prev.shape==a.shape and small_shift(prev,a): continue
    prev=a; m[t]=m.get(t,0)+1
    W=800 if w<h else 1400
    if w>W: a=cv2.resize(a,(W,round(h*W/w)),interpolation=cv2.INTER_AREA)
    cv2.imwrite(f'{out}/{i}.{t}.{m[t]}.webp',a,[cv2.IMWRITE_WEBP_QUALITY,84])
M['_round']=rnd
open('/home/claude/reviewer/shots.js','w').write('window.SHOTS='+json.dumps(M)+';\n')
ids=set(re.findall(r'\["([a-z0-9-]+)","',open('/home/claude/reviewer/pages.js').read()))
print('missing',sorted(ids-set(M)));print('unlisted',sorted(set(M)-ids));l=glob.glob(out+'/*');print(len(l),sum(map(os.path.getsize,l))//1024,'KB')
