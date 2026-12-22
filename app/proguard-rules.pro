# Quy tac R8 cho ban release — muc tieu: xoa sach moi dau vet ten goc va
# luong goi ham, de decompiler (jadx, apktool...) chi con doc duoc bytecode
# ngau nhien, khong con doc duoc "cau chuyen" cua logic/luong man hinh.

# --- Doi ten toi da, gom het class vao 1 goi rong, dung lai ten tung duoc giai phong ---
-repackageclasses ''
-flattenpackagehierarchy ''
-allowaccessmodification
-overloadaggressively
-optimizationpasses 5
-mergeinterfacesaggressively

# --- Khong giu ten file nguon that -> stack trace (neu co) cung vo nghia ---
-renamesourcefileattribute ''

# Khong khai bao -keepattributes nao ca: mac dinh R8 se xoa toan bo
# Signature / InnerClasses / EnclosingMethod / so dong / annotation (bao gom
# ca kotlin.Metadata). Day la buoc quan trong nhat: neu kotlin.Metadata con
# sot lai, cong cu decompile Kotlin (jadx-kotlin, ...) co the doc lai gan
# nguyen ten tham so va cau truc ham dù class/method da bi doi ten.

# --- App khong dung reflection / Parcelable / enum.valueOf(String) nen co
#     the rut gon toi da ma khong lo gay runtime. Neu sau nay them thu vien
#     dung reflection (Gson, Moshi, Room...) can bo sung -keep rieng. ---

# Giu lai cac class he thong Android bat buoc (Activity, hang so R...) da
# duoc dinh kem san qua getDefaultProguardFile("proguard-android-optimize.txt").
