"""Recreate the development classpath from a processed local Forge installation."""
import argparse,hashlib,json,os,subprocess,sys,shutil
from pathlib import Path
from zipfile import ZipFile,ZIP_DEFLATED
h=Path(__file__).resolve().parent
parser=argparse.ArgumentParser(description=__doc__)
for k in ('jdk','libs','tb','out'):parser.add_argument('--'+k,required=True,type=lambda x:Path(x).resolve())
a=parser.parse_args()
def files(name):
 paths=[]
 for rel,digest in json.loads((h/name).read_bytes()).items():
  f=a.libs/rel
  if not f.is_file() or hashlib.sha256(f.read_bytes()).hexdigest()!=digest:raise SystemExit('Missing or mismatched input '+rel)
  paths.append(f)
 return paths
libs=files('libraries.json');tool=libs.pop()
srg,mcp,moj,van=files('mapping-inputs.json')
patch,= [p for p in libs if p.name.endswith('-client.jar') and p.name.startswith('forge-')]
forge,= [p for p in libs if p.name.endswith('-universal.jar') and p.name.startswith('forge-')]
a.out.mkdir(parents=True,exist_ok=False);os.chdir(a.out)
os.environ.update(TEMP=str(a.out),TMP=str(a.out),TMPDIR=str(a.out))
def run(name,args):
 Path(name+'.args').write_text('\n'.join('"'+str(v).replace(chr(92),'/')+'"' for v in args),encoding='utf8')
 with open(name+'.log','wb') as log:
  if subprocess.call([a.jdk/'bin/java','@'+name+'.args'],stdout=log,stderr=subprocess.STDOUT):raise SystemExit('See '+str(a.out/(name+'.log')))
shutil.copy(h/'Maps.java','Maps.java')
run('maps',['-cp',srg,'Maps.java',mcp,moj])
with ZipFile('srg.jar','x',ZIP_DEFLATED) as dest:
 seen=set()
 for jar in (patch,van,forge):
  with ZipFile(jar) as z:
   for k in z.namelist():
    if k in seen or k.startswith('META-INF/') or k.endswith(('/','module-info.class')):continue
    seen.add(k);dest.writestr(k,z.read(k))
run('remap',['-Xmx2G','-jar',tool,'--input','srg.jar','--output','named.jar','--map','srg-named.tsrg','--threads','4',*[arg for jar in libs if jar not in (patch,forge) for arg in ('--lib',jar)]])
with ZipFile(forge) as z:
 rule,=[line for line in z.read('META-INF/accesstransformer.cfg').decode().splitlines() if line.strip().endswith('BlockEntityType$BlockEntitySupplier')]
Path('at.cfg').write_text(rule+'\n',encoding='ascii')
run('access',['-cp',os.pathsep.join(map(str,libs)),'net.minecraftforge.accesstransformer.TransformerProcessor','--inJar','named.jar','--outJar','accessible.jar','--atFile','at.cfg'])
subprocess.run([sys.executable,'-X','utf8',h/'compile-native-recovery.py','--jdk',a.jdk,'--libs',a.libs,'--tb',a.tb,'--named','accessible.jar','--map','named-srg.tsrg','--out','result'],check=True)
