
# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест  
**Оюутан:** Т.Түвшинтөр  
**Оюутны код:** B190910820  

## 1. Лабораторийн ажлын зорилго

Бохь борлуулах автомат машины төгсгөлөг төлөвийн машины (FSM) загварыг Mermaid ашиглан дүрсэлж, загварт үндэслэн шилжилтийн 100 хувийн хамралттай тест боловсруулах. Хязгаарлагдмал гүнтэй бүрэн хайлтын аргаар машины инвариантуудыг шалгаж, илэрсэн алдааг регресс тестээр баталгаажуулан засах.

## 2. Ажлын орчин

### Java

`java -version` командын гаралт:

```text
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment (build 17.0.20.1+1-1-26.04-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.20.1+1-1-26.04-Ubuntu, mixed mode, sharing)
```

### Maven

`mvn -version` командын гаралт:

```text
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.20.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "6.6.87.2-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## 3. Хэсэг A — Төгсгөлөг төлөвийн машины загвар

### 3.1. Машины төлөвүүд

| Төлөв | Тайлбар |
|---|---|
| IDLE | Бохь байгаа боловч зоос оруулаагүй төлөв |
| READY | Зоос оруулсан, бохь гаргахад бэлэн төлөв |
| SOLD_OUT | Бохины нөөц дууссан төлөв |

### 3.2. Үйлдлүүд

| Үйлдэл | Тайлбар |
|---|---|
| insertCoin() | Зоос оруулах |
| ejectCoin() | Зоос буцаах |
| turnCrank() | Бариул эргүүлж бохь авах |
| refill(n) | Машинд n ширхэг бохь нэмэх |

### 3.3. Төлөвийн диаграм

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / false
    IDLE --> IDLE : turnCrank / false
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / false
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / dispense, hasCoin=false
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / dispense, hasCoin=false
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / false
    SOLD_OUT --> SOLD_OUT : ejectCoin / false
    SOLD_OUT --> SOLD_OUT : turnCrank / false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

Төлөвийн машин нь IDLE төлөвийн 4, READY төлөвийн 5, SOLD_OUT төлөвийн 4 буюу нийт 13 үндсэн шилжилттэй. Үүнээс гадна машины анхны бохины тооноос хамаарсан эхлэлийн 2 шилжилттэй.

`refill(n)` үйлдлийн параметр 0 буюу түүнээс бага бол үйлдэл амжилтгүй болж, `false` утга буцаах бөгөөд машины төлөв болон өгөгдөл өөрчлөгдөхгүй.

### 3.4. Инвариантууд

Инвариант нь системийн хүчинтэй төлөв бүрд үнэн байх ёстой нөхцөл юм.

| Инвариант | Нөхцөл | Тайлбар |
|---|---|---|
| I1 | `gumballs >= 0` | Бохины үлдэгдэл сөрөг утгатай байж болохгүй. |
| I2 | `(state == SOLD_OUT) == (gumballs == 0)` | Бохины үлдэгдэл тэг байх нь SOLD_OUT төлөвтэй харилцан адил нөхцөл байна. |
| I3 | `hasCoin == (state == READY)` | Машин зөвхөн READY төлөвт байх үед зоостой байна. |

## 4. Хэсэг B — Шилжилтийн 100 хувийн хамралттай тест

### 4.1. Шилжилтийн хүснэгт

| № | Эх төлөв | Үйлдэл | Нөхцөл (Guard) | Очих төлөв | Тестийн метод |
|---:|---|---|---|---|---|
| 1 | Эхлэл | new GumballMachine(n) | n > 0 | IDLE | `initialState_idle` |
| 2 | Эхлэл | new GumballMachine(n) | n == 0 | SOLD_OUT | `initialState_soldOut` |
| 3 | IDLE | insertCoin | — | READY | `idle_insertCoin_toReady` |
| 4 | IDLE | ejectCoin | — | IDLE | `idle_ejectCoin_staysIdle` |
| 5 | IDLE | turnCrank | — | IDLE | `idle_turnCrank_staysIdle` |
| 6 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_staysIdle` |
| 7 | READY | insertCoin | — | READY | `ready_insertCoin_staysReady` |
| 8 | READY | ejectCoin | — | IDLE | `ready_ejectCoin_toIdle` |
| 9 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_toIdle` |
| 10 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_toSoldOut` |
| 11 | READY | refill(n) | n > 0 | READY | `ready_refill_staysReady` |
| 12 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOut_insertCoin_staysSoldOut` |
| 13 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOut_ejectCoin_staysSoldOut` |
| 14 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOut_turnCrank_staysSoldOut` |
| 15 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_toIdle` |
| 16 | Дурын төлөв | refill(n) | n <= 0 | Өөрчлөлтгүй | `refill_nonPositive_noChange` |

Шилжилт бүрд тусдаа JUnit тест боловсруулсан. Тестүүдэд машиныг шаардлагатай эх төлөвт оруулж, үйлдлийг гүйцэтгэсний дараа очих төлөв, буцаах утга, бохины үлдэгдэл болон гаргасан бохины тоог шалгасан.

### 4.2. Тестийн гүйцэтгэл

Ажиллуулсан команд:

```bash
mvn clean test 2>&1 | tee results/mvn-test-B.txt
```

Бодит гаралт:

```text
Tests run: 16, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 2.384 s
```

| Үзүүлэлт | Үр дүн |
|---|---:|
| Үндсэн шилжилтийн тест | 13 |
| Эхлэлийн төлөвийн тест | 2 |
| Хүчингүй refill үйлдлийн тест | 1 |
| Нийт тест | 16 |
| Амжилттай тест | 16 |
| Амжилтгүй тест | 0 |
| Шилжилтийн хамралт | 100% |

Шилжилтийн хамралт:

**13 / 13 × 100% = 100%**

Гүйцэтгэлийн бүтэн гаралт: [mvn-test-B.txt](results/mvn-test-B.txt)

### 4.3. Тестээр баталгаажуулсан зүйлс ба хязгаарлалт

Бүх 16 тест амжилттай ажилласнаар загварт тодорхойлсон 13 үндсэн шилжилт болон эхлэлийн төлөвүүд сонгосон оролт, шалгах нөхцөлийн хүрээнд зөв ажиллаж байгааг баталгаажуулсан. Гэвч шилжилтийн 100 хувийн хамралт нь бүх дотоод хувьсагчийн утга болон бүх боломжит үйлдлийн дараалалд инвариантууд биелэхийг батлахгүй. Иймээс бүх шилжилтийн тест амжилттай байсан ч системд илрээгүй алдаа байж болно.

## 5. Хэсэг C — Хязгаарлагдмал гүнтэй model checker

### 5.1. Хайлтын арга

`ExplorerTest.java` файлд JUnit тест хэлбэрээр хязгаарлагдмал гүнтэй бүрэн хайлтын алгоритм хэрэгжүүлсэн.

Хайлтад дараах дөрвөн үйлдлийг ашигласан:

- insertCoin()
- ejectCoin()
- turnCrank()
- refill(2)

Машины эхний бохины тоог 0, 1, 3 гэсэн гурван утгаар сонгож, хайлтын гүнийг 0-ээс 5 хүртэл өсгөсөн.

Үйлдлийн дараалал бүрд шинээр `GumballMachine` объект үүсгэн, тухайн дарааллын үйлдлүүдийг гүйцэтгэсний дараа I1, I2, I3 инвариантуудыг шалгасан.

Зөрчил илэрсэн үед хайлтыг зогсоохгүйгээр үргэлжлүүлж, нийт зөрчилтэй дарааллын тоог тоолсон. Хайлтын гүнийг өсгөх аргаар хэрэгжүүлсэн тул анх илэрсэн зөрчил нь хамгийн богино сөрөг жишээ болно.

### 5.2. Боломжит дарааллын тоо

| Хайлтын гүн | Нэг эхлэлд | Гурван эхлэлд |
|---:|---:|---:|
| 0 | 1 | 3 |
| 1 | 4 | 12 |
| 2 | 16 | 48 |
| 3 | 64 | 192 |
| 4 | 256 | 768 |
| 5 | 1024 | 3072 |
| Нийт | 1365 | 4095 |

Нийт дарааллын тоо:

**3 × (4⁰ + 4¹ + 4² + 4³ + 4⁴ + 4⁵) = 4095**

### 5.3. Checker-ийн бодит үр дүн

Ажиллуулсан команд:

```bash
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-bug.txt
```

Бодит гаралт:

```text
Checked sequences: 4095
Violating sequences: 196
Shortest counterexample: Initial gumballs: 1, Sequence: [insertCoin, turnCrank], Violated: [I3]

Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
Total time: 2.256 s
```

| Үзүүлэлт | Үр дүн |
|---|---:|
| Шалгасан дараалал | 4095 |
| Зөрчилтэй дараалал | 196 |
| Зөрчилгүй дараалал | 3899 |
| Хамгийн богино сөрөг жишээний урт | 2 |
| Хамгийн богино жишээнд зөрчигдсөн инвариант | I3 |

Гүйцэтгэлийн бүтэн гаралт: [checker-bug.txt](results/checker-bug.txt)

### 5.4. Хамгийн богино сөрөг жишээ

Эхний бохины тоо: 1

Үйлдлийн дараалал:

```text
insertCoin() -> turnCrank()
```

| Алхам | Үйлдэл | Төлөв | gumballs | hasCoin | dispensed |
|---:|---|---|---:|---|---:|
| 0 | new GumballMachine(1) | IDLE | 1 | false | 0 |
| 1 | insertCoin() | READY | 1 | true | 0 |
| 2 | turnCrank() | SOLD_OUT | 0 | true | 1 |

Сүүлийн бохийг гаргасны дараа машин SOLD_OUT төлөвт шилжсэн боловч `hasCoin` хувьсагчийн утга `true` хэвээр үлдсэн.

I3 инвариантын дагуу:

```text
hasCoin == (state == READY)
true == false
```

Иймээс I3 инвариант зөрчигдсөн.

### 5.5. Хэсэг B-ийн тестүүд алдааг илрүүлээгүй шалтгаан

`ready_turnCrank_toSoldOut()` тест нь сүүлийн бохийг гаргасны дараах төлөв, үйлдлийн буцаах утга, бохины үлдэгдэл болон гаргасан бохины тоог шалгасан боловч `hasCoin` хувьсагчийн утгыг шалгаагүй.

Иймээс тухайн шилжилтийн тест амжилттай ажилласан ч I3 инвариант зөрчигдсөн хэвээр байсан. Харин model checker үйлдлийн дараалал бүрийн төгсгөлийн төлөвт гурван инвариантыг системтэй шалгаснаар уг алдааг илрүүлсэн.

## 6. Хэсэг D — Алдааг засах ба дахин баталгаажуулах

### 6.1. D1 — Регресс тест

Илэрсэн хамгийн богино сөрөг жишээнд үндэслэн `GumballMachineTest.java` файлд дараах регресс тестийг нэмсэн.

```java
@Test
void regression_lastGumball_clearsCoin() {
    GumballMachine m = new GumballMachine(1);

    assertTrue(m.insertCoin());
    assertTrue(m.turnCrank());

    assertEquals(SOLD_OUT, m.getState());
    assertEquals(0, m.getGumballs());
    assertEquals(1, m.getDispensed());

    assertFalse(m.hasCoin(),
            "I3: SOLD_OUT төлөвт зоос үлдэх ёсгүй");
}
```

Ажиллуулсан команд:

```bash
mvn test -Dtest=GumballMachineTest 2>&1 | tee results/mvn-test-regression-red.txt
```

Бодит гаралт:

```text
Tests run: 17, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
Total time: 2.200 s
```

Амжилтгүй болсон тест:

```text
regression_lastGumball_clearsCoin

I3: SOLD_OUT төлөвт зоос үлдэх ёсгүй
expected: <false> but was: <true>
```

Регресс тест нь үндсэн кодыг засахаас өмнө I3 инвариантын зөрчлийг баталгаажуулсан. Тест болон улаан үр дүнг `c0f1184` commit-д хадгалсан.

Гүйцэтгэлийн бүтэн гаралт: [mvn-test-regression-red.txt](results/mvn-test-regression-red.txt)

### 6.2. D2 — Алдааны шалтгаан ба засвар

`GumballMachine.java` файлын `turnCrank()` методод `hasCoin = false` үйлдэл зөвхөн бохины үлдэгдэл тэгээс их байх нөхцөлд гүйцэтгэгдэж байсан.

Сүүлийн бохийг гаргах үед уг үйлдэл гүйцэтгэгдэхгүйгээр машин SOLD_OUT төлөвт шилжиж байсан нь I3 инвариантын зөрчлийн үндсэн шалтгаан болсон.

Засварын бодит ялгаа:

```diff
@@ -60,8 +60,8 @@ public class GumballMachine {
         if (state != State.READY) return false;
         gumballs--;
         dispensed++;
+        hasCoin = false;
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
         } else {
             state = State.SOLD_OUT;
```

`hasCoin = false` үйлдлийг нөхцөлт салаалалтын өмнө байрлуулснаар бохь амжилттай гаргах бүрд зоосны төлөв цэвэрлэгддэг болсон.

Үндсэн кодын засвар зөвхөн `cd117c3` commit-д хийгдсэн.

### 6.3. Model checker-ийн дахин баталгаажуулалт

Ажиллуулсан команд:

```bash
mvn test -Dtest=ExplorerTest 2>&1 | tee results/checker-clean.txt
```

Бодит гаралт:

```text
Checked sequences: 4095
Violating sequences: 0
Shortest counterexample: None

Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 2.387 s
```

Гүйцэтгэлийн бүтэн гаралт: [checker-clean.txt](results/checker-clean.txt)

### 6.4. Бүх тестийн эцсийн үр дүн

Ажиллуулсан команд:

```bash
mvn clean test 2>&1 | tee results/mvn-test-final.txt
```

Бодит гаралт:

```text
Running mn.edu.must.sqat.GumballMachineTest
Tests run: 17, Failures: 0, Errors: 0, Skipped: 0

Running mn.edu.must.sqat.ExplorerTest
Checked sequences: 4095
Violating sequences: 0
Shortest counterexample: None
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0

Results:
Tests run: 18, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
Total time: 2.050 s
```

| Үзүүлэлт | Засварын өмнө | Засварын дараа |
|---|---:|---:|
| Checker шалгасан дараалал | 4095 | 4095 |
| Зөрчилтэй дараалал | 196 | 0 |
| Зөрчилгүй дараалал | 3899 | 4095 |
| Регресс тест | FAILURE | SUCCESS |
| Checker тест | FAILURE | SUCCESS |

Эцсийн байдлаар 16 шилжилт болон эхлэлийн нөхцөлийн тест, 1 регресс тест, 1 model checker тест буюу нийт 18 JUnit тест амжилттай ажилласан.

Гүйцэтгэлийн бүтэн гаралт: [mvn-test-final.txt](results/mvn-test-final.txt)

### 6.5. Хязгаарлагдмал гүнтэй шалгалтын хязгаарлалт

Хайлтын гүн 5 хүртэлх бүх 4095 дараалалд зөрчил илрээгүй нь зөвхөн шалгасан оролт, үйлдэл болон хайлтын гүний хүрээнд инвариантууд биелж байгааг баталгаажуулна. Харин 5-аас урт дараалал, өөр эхлэлийн утга болон `refill(2)`-оос бусад параметрийн бүх боломжийг хамраагүй тул системийг бүхэлд нь алдаагүй гэж батлах боломжгүй. Үйлдлийн төрөл болон хайлтын гүн нэмэгдэх тусам шалгах дарааллын тоо экспоненциал хурдаар өсдөг.

## 7. Git commit-ийн түүх

| Commit | Гүйцэтгэсэн ажил |
|---|---|
| `519096d` | Starter төслийн эх код |
| `c1ea871` | Mermaid төлөвийн диаграм |
| `b234594` | Шилжилтийн тестүүд болон B хэсгийн үр дүн |
| `2c29d81` | Model checker болон I3 инвариантын зөрчил |
| `c0f1184` | Регресс тест болон улаан үр дүн |
| `cd117c3` | Алдааны засвар болон эцсийн хэмжилт |

Үндсэн кодын өөрчлөлтийг дараах командаар шалгасан:

```bash
git log --oneline -- src/main/
```

Бодит гаралт:

```text
cd117c3 (HEAD -> main) D2: Fix I3 violation for insertCoin -> turnCrank with 1 gumball
519096d Starter
```

Эх кодыг Starter commit-оос хойш зөвхөн D2 шатанд өөрчилсөн.

## 8. Дүгнэлт

Энэхүү лабораторийн ажлаар бохь борлуулах автомат машины төгсгөлөг төлөвийн загварыг байгуулж, загварт үндэслэн тест боловсруулах аргыг хэрэгжүүлсэн. Нийт 13 үндсэн шилжилт, 2 эхлэлийн шилжилт болон хүчингүй refill үйлдлийг хамарсан 16 тест амжилттай ажилласан. Гэвч шилжилтийн 100 хувийн хамралт нь системийн бүх дотоод нөхцөл зөв байгааг батлахгүй болохыг I3 инвариантын зөрчлөөр тогтоосон. Хязгаарлагдмал гүнтэй model checker нь 4095 боломжит дарааллыг шалгаж, 196 зөрчилтэй дараалал болон хоёр үйлдлээс бүрдэх хамгийн богино сөрөг жишээг илрүүлсэн. Уг сөрөг жишээнд үндэслэн регресс тест боловсруулж, үндсэн кодын алдааг зассанаар бүх 18 тест амжилттай ажиллаж, зөрчилтэй дарааллын тоо тэг болсон. Загварт суурилсан тест нь тодорхой шилжилтүүдийн хэрэгжилтийг шалгадаг бол инвариантын шалгалт нь олон үйлдлийн дараалалд системийн үндсэн нөхцөлүүд хадгалагдаж байгаа эсэхийг шалгадаг. TLA+ болон түүний TLC model checker нь энэ лабораторийн C хэсгийн төлөвийн орон зайн хайлт, инвариантын шалгалтыг илүү нарийн төвөгтэй системийн загварт өргөжүүлж, аюулгүй байдлын болон хугацааны шинж чанартай нөхцөлүүдийг шалгах боломж олгодог. Иймд загварт суурилсан тест, инвариантын шалгалтыг хослуулан ашиглах нь программ хангамжийн найдвартай байдлыг нэмэгдүүлэх боловч хязгаарлагдмал шалгалтын үр дүнг системийн бүрэн зөв ажиллагааны баталгаа гэж үзэх боломжгүй юм.

