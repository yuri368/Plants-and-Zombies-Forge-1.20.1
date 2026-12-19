"""Offline release builder. Requires Python 3.10+ and JDK 17."""
from pathlib import Path
from zipfile import ZipFile,ZipInfo,ZIP_DEFLATED
import argparse,hashlib,os,json,re,shutil,subprocess
here=Path(__file__).resolve().parent
src=here.parents[1]/'源码'
parser=argparse.ArgumentParser(description=__doc__)
for key in ('jdk','libs','named','map','tb','out'):parser.add_argument('--'+key,required=True,type=lambda t:Path(t).resolve())
a=parser.parse_args()
def sha(f):return hashlib.sha256(f.read_bytes()).hexdigest()
def check(ok,msg):
 if not ok:raise SystemExit(msg)
libs=[]
for rel,digest in json.loads((here/'libraries.json').read_bytes()).items():
 f=a.libs/rel
 check(f.is_file() and sha(f)==digest,'Missing or mismatched library '+rel)
 libs.append(f)
tool=libs.pop()
check('ForgeAutoRenamingTool' in tool.name,'Invalid remapper')
check(sha(a.tb)=='c77a13e3879f9f991cf592abac60ad0c6d2ed17f5ff697ec2db3872b22902d4a','Expected TerraBlender Forge 3.0.1.10')
for f in (a.named,a.map):print(f.name,sha(f))
check(subprocess.check_output([a.jdk/'bin/javac','-version'],text=True).startswith('javac 17.'),'JDK 17 required')
a.out.mkdir(parents=True,exist_ok=False)
os.chdir(a.out)
os.environ.update(TEMP=str(a.out),TMP=str(a.out),TMPDIR=str(a.out))
shutil.copytree(src/'src/main/java','sources')
props=dict(line.split('=',1) for s in (src/'gradle.properties').read_text(encoding='utf8').splitlines() if (line:=s.strip()) and not line.startswith('#') and '=' in line)
def run(name,args):
 path=name+'.args'
 Path(path).write_text('\n'.join('"'+str(x).replace(chr(92),'/')+'"' for x in args),encoding='utf8')
 with open(name+'.log','wb') as log:
  check(subprocess.call([a.jdk/'bin'/name,'@'+path],stdout=log,stderr=subprocess.STDOUT)==0,'See '+str(a.out/(name+'.log')))
cp=[a.named,*libs,a.tb]
run('javac',['--release','17','-proc:none','-encoding','UTF-8','-cp',os.pathsep.join(map(str,cp)),'-d','classes',*sorted(Path('sources').rglob('*.java'))])
def put(z,k,data):
 info=ZipInfo(k);info.compress_type=ZIP_DEFLATED;info.external_attr=0o100644<<16
 z.writestr(info,data)
with ZipFile('dev.jar','x') as z:
 for base in [Path('classes'),src/'src/main/resources']:
  for f in sorted(base.rglob('*')):
   if not f.is_file():continue
   k=f.relative_to(base).as_posix();v=f.read_bytes()
   if k in ('META-INF/mods.toml','pack.mcmeta'):v=re.sub(r'\$\{(\w+)\}',lambda m:props[m[1]],v.decode()).encode()
   put(z,k,v)
run('java',['-Xmx2G','-jar',tool,'--input','dev.jar','--output','mapped.jar','--map',a.map,'--threads','3',*[x for f in cp for x in ('--lib',f)]])
target=Path('Plants_and_Zombies_Forge_1.20.1_'+props['mod_version']+'.jar')
with ZipFile('mapped.jar') as z:
 names=sorted(k for k in z.namelist() if not k.endswith('/'))
 check(not z.testzip() and len(set(names))==len(names),'Invalid archive')
 check({'META-INF/mods.toml','LICENSE','joshxviii/plantz/forge1201/Plantz.class'}<=set(names),'Missing production files')
 check(not any('GameTest' in k or 'RosterMutationTests' in k or k.endswith('/arena.nbt') or k.endswith('.class') and not k.startswith('joshxviii/plantz/') for k in names),'Unexpected test or external content')
 with ZipFile(target,'x') as final:
  for k in names:put(final,k,z.read(k))
print(target,len(names),sha(target))
