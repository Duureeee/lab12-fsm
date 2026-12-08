# Лаборатори №12: Загварт суурилсан тест ба мини model checker

**Овог нэр:** Б.Дүүрэнбилэг  
**Оюутны код:** B232270032

### Орчин

```
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-24.04.1-Ubuntu, mixed mode, sharing)
```

```
[1mApache Maven 3.8.7[m
Maven home: /usr/share/maven
Java version: 17.0.21.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en, platform encoding: UTF-8
OS name: "linux", version: "5.15.167.4-microsoft-standard-wsl2", arch: "amd64", family: "unix"
```

## Хэсэг A: FSM (Mermaid)

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / hasCoin=true (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n (true)

    READY --> READY : insertCoin / илүү зоос буцаана (false)
    READY --> IDLE : ejectCoin / hasCoin=false (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false (true)
    READY --> READY : refill(n) [n > 0] / gumballs+=n (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n (true)
```

Нийт 13 шилжилт (IDLE 4, READY 5, SOLD_OUT 4) + эхлэлийн 2. Аль ч төлөвт `refill(n)` [n <= 0] нь өөрчлөлтгүй (false), үүнийг хүснэгтэд нэмэлт мөрөөр тэмдэглэв.

## Хэсэг B: Шилжилтийн хүснэгт ба тестүүд

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---|---|---|---|---|---|
| S1 | [*] | new GumballMachine(n) | n > 0 | IDLE | `init_positive_goesToIdle` |
| S2 | [*] | new GumballMachine(n) | n == 0 | SOLD_OUT | `init_zero_goesToSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `idle_insertCoin_goesToReady` |
| 2 | IDLE | ejectCoin | — | IDLE | `idle_ejectCoin_ignored` |
| 3 | IDLE | turnCrank | — | IDLE | `idle_turnCrank_ignored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idle_refill_staysIdle` |
| 5 | READY | insertCoin | — | READY | `ready_insertCoin_ignored` |
| 6 | READY | ejectCoin | — | IDLE | `ready_ejectCoin_goesToIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `ready_turnCrank_manyLeft_goesToIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `ready_turnCrank_lastOne_goesToSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `ready_refill_staysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOut_insertCoin_rejected` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOut_ejectCoin_ignored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOut_turnCrank_ignored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOut_refill_goesToIdle` |
| + | дурын | refill(n) | n <= 0 | өөрчлөлтгүй | `any_refillNonPositive_ignored` |

**Үр дүн** (`results/mvn-test-B.txt`): `Tests run: 16, Failures: 0, Errors: 0, Skipped: 0`, бүгд ногоон.

**Тэмдэглэл:** Ubuntu-гийн Maven 3.8.7 хуучин compiler plugin ашиглаж "Source option 5" алдаа өгсөн тул `pom.xml`-д `maven-compiler-plugin 3.11.0`-г тодорхой зааж өгсөн.

**Юу батлав / юу баталж чадахгүй вэ.** Эдгээр тестүүд FSM-ийн 13 шилжилт бүр нэг удаа ажилласан, мөн тус бүр зөв очих төлөв, буцаах утга, үлдэгдэл/dispensed өгч байгааг баталж байна (шилжилтийн 100% хамралт). Гэхдээ тест бүр зөвхөн спецификацид заасан хэдэн утгыг шалгадаг тул `hasCoin` гэх мэт шалгаагүй талбарын буруу утгыг, мөн олон алхамтай дарааллын дараа үүсэх төлөвийг харахгүй. Өөрөөр хэлбэл "шилжилт бүр ажилласан" гэдэг нь "инвариант үргэлж хадгалагдана" гэсэн үг биш.
