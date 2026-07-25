# Ceylix POS — React Frontend

Backend eke `CustomerController`, `ItemController`, `OrderController` walata match wena UI ekak. Customers CRUD, Items CRUD, saha "New Sale" (order placing) receipt-style screen ekak thiyenawa.

## 1. Run karana vidiya (VS Code / terminal ekak use karala)

Mek project eka **IntelliJ Spring Boot project ekem thiyanna epa** — vena folder ekak vidiyata thiyaganna (backend repo eke pituwahal, eth vena thanaka).

```bash
cd pos-frontend
npm install
npm run dev
```

Then browser eke `http://localhost:5173` open karanna. Vite dev server eka default vidiyata mek port ekema thamai run wenne.

## 2. Backend eka run karanna one

Spring Boot backend eka `localhost:8080` walin run wenna one (axiosClient.js eke base URL eka ehema set karala thiyenne). Vena port ekak nam, `src/api/axiosClient.js` eke `baseURL` eka wenas karanna.

## 3. Fix karanna one backend bug ekak (delete endpoints)

Mama code eka balana gaman dekapu deyak — `CustomerController` saha `ItemController` dekema `@DeleteMapping` eke path variable ekak nathuwa thiyenne:

```java
// dan mehema thiyenne — {id} nathi eka
@DeleteMapping
public ResponseEntity<...> deleteCustomer(@PathVariable String id){ ... }
```

Mek `@PathVariable` ekakට bind wena URL segment ekak nathi nisa runtime eke error ekak denawa. Fix eka:

```java
@DeleteMapping("/{id}")
public ResponseEntity<...> deleteCustomer(@PathVariable String id){ ... }
```

`ItemController` ekath ehema fix karanna (`@DeleteMapping("/{id}")`). Frontend eka dan hadala thiyenne mek fix eka assume karagena (`DELETE /api/v1/customer/{id}` saha `DELETE /api/v1/item/{id}`).

## 4. CORS

Controllers walata dan tiyena `@CrossOrigin("*")` eka enough — vena wenas karanna one deyak nehe.

## 5. Project structure

```
src/
  api/            axios calls to your controllers (customerApi, itemApi, orderApi)
  components/     Sidebar, Toast
  hooks/          useToast
  pages/          Customers.jsx, Items.jsx, Orders.jsx
  App.jsx         routes + layout
  index.css       design tokens (receipt/POS terminal theme)
```

## 6. Order placing gැna

"New Sale" screen eke item tile ekak click karama receipt ekata add wenawa, quantity edit karanna puluwan, total eka auto calculate wenawa. "Place order" click karama backend ekata `OrderDto` (orderId, customerId, date, orderDetailsDTOOList) POST karanawa — oyage `OrderController`/`OrderService` eka ehema handle karanna one vidiyatama.
