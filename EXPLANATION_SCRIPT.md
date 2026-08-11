# Explanation Script — Hotel Reservation System

Everything you need to record the LinkedIn video and answer questions confidently.

---

## PART 1 — Video Script (~2 minutes)

> **[Screen: README open]**
>
> "Hi, I'm Noor. This is Task 4 of my CodeAlpha Java internship — a hotel reservation
> system, built in pure Java with no external libraries.
>
> **[Run it]**
>
> The hotel has twelve rooms across three categories — Standard, Deluxe and Suite.
>
> **[Menu 1 — categories]**
>
> Each category carries its own price and maximum occupancy. I modelled that as an
> enum rather than plain strings, so the price of a Deluxe room is defined in exactly
> one place in the entire project. Change it there and it changes everywhere.
>
> **[Menu 2 — search Deluxe, some dates]**
>
> Here I search for Deluxe rooms over a date range. All four are free.
>
> **[Menu 3 — book room 201]**
>
> I'll book 201. It shows the total, asks me to confirm before charging, then takes
> card details. If the card isn't sixteen digits it's declined and — importantly —
> no booking is created. A declined payment leaves no orphan reservation.
>
> Booking confirmed, with a booking ID and a transaction ID.
>
> **[Menu 2 — search the SAME dates again]**
>
> Now the same search shows only three rooms. 201 is gone.
>
> **[Menu 2 — search dates starting on the checkout date]**
>
> But watch this. My guest checks out on the 4th. If I search from the 4th onwards,
> 201 is available again — because a checkout and a check-in on the same day don't
> clash. The room gets turned over. That's the date-overlap logic and it's the heart
> of the project: two bookings clash only if one starts before the other ends *and*
> ends after the other starts.
>
> **[Menu 7 — report]**
>
> The report breaks down rooms, bookings and revenue by category.
>
> **[Menu 4 — cancel]**
>
> When I cancel, the room frees up, a refund is triggered, and revenue drops back —
> because cancelled bookings are excluded from earnings.
>
> **[Exit and restart]**
>
> Everything persists to file, and booking IDs continue from where they stopped
> rather than restarting at one.
>
> Code's on GitHub, link below. Thanks for watching."

---

## PART 2 — Demo Order (follow this exactly)

Use dates a **few weeks in the future** — past dates are rejected by design.

1. `1` → view room categories
2. `2` → category `2` (Deluxe), check-in `2026-09-01`, check-out `2026-09-04` → 4 rooms free
3. `3` → book: category `2`, same dates, room `201`, name, phone, guests `2`, `y`,
   payment `1`, card `4111111111111111`
4. `2` → **same dates again** → now only 3 rooms (this is the money shot)
5. `2` → check-in `2026-09-04`, check-out `2026-09-06` → **201 is back** (same-day turnover)
6. `6` → all active bookings
7. `7` → occupancy & revenue report
8. `4` → cancel `BK0001` → confirm `y` → note the refund message
9. `7` → report again — revenue has dropped
10. `0` → exit, then **restart** to show bookings loading back

**Optional extra:** try booking with card `1234` to show the payment decline.

---

## PART 3 — What Each Class Does (one line each)

| Class | Responsibility |
|-------|----------------|
| `RoomType` | Enum — Standard/Deluxe/Suite, each carrying its price and max occupancy |
| `Room` | A physical room — number, category, floor |
| `Reservation` | One booking + the date-overlap rule + nights and total amount |
| `Payment` | Simulated gateway — validates the card, generates a transaction ID |
| `Hotel` | All rooms and bookings — availability search, booking and cancellation rules |
| `BookingException` | Custom exception for a rejected booking |
| `FileStorage` | Saves/loads `data/reservations.txt` |
| `ConsoleView` | Every line of formatted output |
| `InputHelper` | Validated input, including date parsing |
| `Main` | Menu loop — reads a choice and delegates |

**The one-sentence version:** *"Room knows what it is, Reservation knows when it's
taken, and Hotel is the only class that decides whether a booking can happen."*

---

## PART 4 — Likely Questions and Answers

**Q: Explain the date-overlap logic.** *(most likely question — know this cold)*
A: Two date ranges clash if one starts before the other ends AND ends after the other
starts: `checkIn.isBefore(otherCheckOut) && checkOut.isAfter(otherCheckIn)`. I used
strict before/after rather than "or equal to" on purpose — if a guest checks out on the
4th and another checks in on the 4th, that's not a clash, the room is turned over the
same day. Using `!isAfter` there would wrongly block a perfectly valid booking.

**Q: Why is Room not storing whether it's booked?**
A: Because "booked" isn't a property of a room — it depends entirely on which dates
you're asking about. Room 201 is booked in September and free in October at the same
time. So availability is a question you ask `Hotel` with a date range, not a boolean
flag on `Room`. That decision is what makes the whole system work.

**Q: Why an enum for RoomType instead of a String?**
A: Three reasons. The set of categories is fixed and known, so an enum is the right
type. The compiler catches typos — `RoomType.DELUX` won't compile, but the string
`"Delux"` would silently fail at runtime. And the enum carries the price and occupancy
with it, so those values are defined once instead of being scattered.

**Q: Why does the booking happen after payment and not before?**
A: Order matters. I validate everything first, then take payment, and only add the
reservation to the list if the payment succeeded. If I stored the booking first and the
payment failed, I'd have an unpaid reservation blocking a real room. So a declined card
leaves no trace.

**Q: How is the total calculated?**
A: `ChronoUnit.DAYS.between(checkIn, checkOut)` gives the number of nights — note
nights, not days. Checking in on the 1st and out on the 4th is 3 nights, not 4. Multiply
by the room type's price per night.

**Q: How do booking IDs survive a restart?**
A: `Hotel` has a counter that generates BK0001, BK0002 and so on. When loading from
file, `restoreReservation` parses the numeric part of each ID and pushes the counter past
the highest one it sees. Without that, a restart would restart at BK0001 and create
duplicate IDs.

**Q: Why does the payment fail sometimes?**
A: Deliberate. Valid cards succeed about 90% of the time. A booking system that assumes
payments always succeed never gets tested on the failure path — and the failure path is
where the bugs are. It forced me to make sure a declined payment doesn't leave a booking
behind.

**Q: What happens to a cancelled booking's revenue?**
A: `getTotalRevenue()` only counts active reservations, so cancelling immediately removes
that amount. The booking isn't deleted though — it stays in the list marked CANCELLED,
so the report can still show how many cancellations there were. Deleting it would lose
that history.

**Q: How would you extend this?**
A: Seasonal pricing — rates change by date rather than being fixed on the enum. A
cancellation policy where cancelling within 24 hours forfeits part of the payment. Room
service charges added to the bill. And a proper database instead of a text file, which
would only mean rewriting `FileStorage`.

---

## PART 5 — If a Demo Goes Wrong

- **"Check-in date cannot be in the past"** → the demo dates in this file may have passed. Use dates a few weeks ahead.
- **Payment declined** → the card must be exactly 16 digits. Use `4111111111111111`. There's also a built-in ~10% random decline — just try again.
- **"Room is not in the available list above"** → you typed a room number that isn't free for those dates. Pick one from the table shown.
- **Old bookings appear on startup** → that's the save file loading, which is intentional. Delete the `data` folder for a clean demo.
- **Date format error** → use `yyyy-MM-dd`, e.g. `2026-09-01`. You can also type `today`.
