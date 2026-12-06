
# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест  
**Оюутан:** Т.Түвшинтөр  
**Оюутны код:** B190910820

## Хэсэг A — Төлөвийн машины загвар (FSM)

Бохь зарагч машин нь IDLE (зоосгүй), READY (зоос орсон), SOLD_OUT (бохь дууссан) гэсэн гурван төлөвтэй. Машины төлөвүүдийн хоорондох шилжилтийг дараах диаграмаар дүрслэв.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new(n) [n > 0]
    [*] --> SOLD_OUT : new(n) [n == 0]

    IDLE --> READY : insertCoin / true, hasCoin=true
    IDLE --> IDLE : ejectCoin / false
    IDLE --> IDLE : turnCrank / false
    IDLE --> IDLE : refill(n) [n > 0] / true, gumballs+=n

    READY --> READY : insertCoin / false
    READY --> IDLE : ejectCoin / true, hasCoin=false
    READY --> IDLE : turnCrank [gumballs > 1] / true, dispense
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / true, dispense
    READY --> READY : refill(n) [n > 0] / true, gumballs+=n

    SOLD_OUT --> SOLD_OUT : insertCoin / false
    SOLD_OUT --> SOLD_OUT : ejectCoin / false
    SOLD_OUT --> SOLD_OUT : turnCrank / false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / true, gumballs+=n
```

### Инвариантууд

- **I1:** `gumballs >= 0`
- **I2:** `state == SOLD_OUT` ⇔ `gumballs == 0`
- **I3:** `hasCoin == true` ⇔ `state == READY`

`refill(n)` үйлдэлд `n <= 0` бол `false` буцааж, машины төлөв болон өгөгдөл өөрчлөгдөхгүй.

Диаграмд 13 үндсэн шилжилт, 2 эхлэлийн шилжилтийг оруулсан. Үл тоомсорлогдох үйлдлүүдийг өөрийн төлөвтөө буцах шилжилтээр дүрсэлсэн.
