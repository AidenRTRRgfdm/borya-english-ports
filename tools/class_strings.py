"""Read Java class-file constant pools without loading Minecraft classes."""
def constants(b):
 pos=10;i=1;cp=[None]
 while i<int.from_bytes(b[8:10],'big'):
  kind=b[pos];pos+=1
  if kind==1:
   k=int.from_bytes(b[pos:pos+2],'big');pos+=2
   data=b[pos:pos+k].replace(b'\xc0\x80',b'\0').decode('utf-8','surrogatepass');pos+=k
  else:
   k={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[kind];data=b[pos:pos+k];pos+=k
  cp.append((kind,data))
  if kind in (5,6):cp.append(None);i+=1
  i+=1
 return cp
