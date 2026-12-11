# A client that pages or sorts a list gets at most 100 rows, sorted only by the fields the list allows.
# touches: src/main/java/com/skippit/common/PageFilters.java src/main/java/com/skippit/common/RepositoryUtils.java src/main/java/com/skippit/booking/UserBookingsRest.java src/main/java/com/skippit/booking/BusinessBookingsRest.java src/main/java/com/skippit/booking/BookingService.java src/main/java/com/skippit/listing/SkippersListingRest.java src/main/java/com/skippit/messaging/ConversationsRest.java src/main/java/com/skippit/search/SearchRest.java
# expects: a page size of 100 is accepted on every paged list (PageFilters.java: PageFilters) -> Accept the largest page
# expects: a page size above 100 is refused with 400 on every paged list (PageFilters.java: PageFilters) -> Refuse page sizes out of range
# expects: a page size of zero or less is refused with 400 on every paged list (PageFilters.java: PageFilters) -> Refuse page sizes out of range
# expects: an empty page size or one that is not a number is refused with 400 on every paged list (PageFilters.java: PageFilters) -> Refuse page sizes out of range
# expects: a negative, empty or far too large page number is refused with 400 on every paged list (PageFilters.java: PageFilters) -> Refuse page numbers out of range
# expects: sorting a list by a field it does not allow, such as another person's password hash, is refused with 400 (RepositoryUtils.java: getOrderList) -> Refuse sort fields off the list
# expects: an unknown sort field, or an allowed field listed next to one that is not, is refused with 400 (RepositoryUtils.java: getOrderList) -> Refuse sort fields off the list
# expects: the sort fields a list allows still work in both directions (RepositoryUtils.java: getOrderList) -> Accept allowed sort fields

p=verify-paging-limits
me=$p-me
them=$p-them
conv=""
cleanup() { [[ -z "$conv" ]] || conversation --delete "$conv" || true; }

account $me business > /dev/null
account $them user > /dev/null
conv=$(conversation $me $them)
sorted_lists=(/api/user/bookings /api/business/bookings /api/business/listings/skippers /api/conversations "/api/conversations/$conv/messages")
lists=("${sorted_lists[@]}" /api/search/crew /api/search/yachts)
refuse() { api --as $me --expect 400 GET "$1" > /dev/null; }

step "Accept the largest page" "Every paged list answers 200 for 100 rows per page."
for list in "${lists[@]}"; do api --as $me GET "$list?size=100" > /dev/null; done
api --as $me GET "/api/user/bookings?size=100" | jq -e '.page.size == 100' > /dev/null

step "Refuse page sizes out of range" "Every paged list answers 400 for 101, 1000000, 0, -1, empty and abc rows per page."
for list in "${lists[@]}"; do
  for size in 101 1000000 0 -1 "" abc; do refuse "$list?size=$size"; done
done
api --as $me --expect 400 GET "/api/search/crew?size=1000000" > "$EVIDENCE/size-refused.json"
jq -e '.errors[0].code == "must be less than or equal to 100"' "$EVIDENCE/size-refused.json" > /dev/null

step "Refuse page numbers out of range" "Every paged list answers 400 for page -1, an empty page and page 2147483647."
for list in "${lists[@]}"; do
  for page in -1 "" 2147483647; do refuse "$list?page=$page"; done
done

step "Refuse sort fields off the list" "Every sorted list answers 400 for a password hash, an unknown field, the id, and an allowed field followed by one that is not."
refuse "/api/conversations?sort=participant2.credentials.password:ASC"
refuse "/api/user/bookings?sort=product.user.credentials.password:ASC"
refuse "/api/business/bookings?sort=user.credentials.password:ASC"
for list in "${sorted_lists[@]}"; do
  for sort in nosuchfield:ASC id:ASC insertedAt:ASC,id:ASC; do refuse "$list?sort=$sort"; done
done

step "Accept allowed sort fields" "Bookings, listings and messages sort by insertedAt, conversations by updatedAt, and the searches by insertedAt and price, in both directions."
for direction in ASC DESC; do
  for list in /api/user/bookings /api/business/bookings /api/business/listings/skippers "/api/conversations/$conv/messages" /api/search/crew /api/search/yachts; do
    api --as $me GET "$list?sort=insertedAt:$direction" > /dev/null
  done
  api --as $me GET "/api/conversations?sort=updatedAt:$direction" > /dev/null
  api --as $me GET "/api/search/crew?sort=price:$direction" > /dev/null
  api --as $me GET "/api/search/yachts?sort=price:$direction" > /dev/null
done
