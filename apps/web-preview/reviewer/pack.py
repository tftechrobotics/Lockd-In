# Packs the pictures into one JSON file per group, loaded by the page when that group is opened.
import json,base64,glob,os,re
R='/home/claude/reviewer/';src=open(R+'pages.js').read()
M=json.loads(open(R+'shots.js').read()[len('window.SHOTS='):].rstrip(';\n'))
for f in glob.glob(R+'pack/*'):os.remove(f)
os.makedirs(R+'pack',exist_ok=True)
for g in re.split(r'\n \["',src)[1:]:
    name=g.split('"')[0];slug=re.sub('[^a-z]+','-',name.lower());d={}
    for i in re.findall(r'\["([a-z0-9-]+)","',g):
        for t in('light','dark'):
            for n in range(1,M[i].get(t,0)+1):d[f'{i}.{t}.{n}']=base64.b64encode(open(f'{R}shots/{i}.{t}.{n}.webp','rb').read()).decode()
    json.dump(d,open(f'{R}pack/{slug}.json','w'));print(slug,len(d),os.path.getsize(f'{R}pack/{slug}.json')//1024,'KB')
