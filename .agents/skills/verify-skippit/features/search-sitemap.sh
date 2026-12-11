# The website lists every public skipper and yacht page in its sitemap, whatever their dates.
# touches: src/main/java/com/skippit/search/SearchRest.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/skipper/SkipperRepository.java src/main/java/com/skippit/yacht/YachtRepository.java src/main/java/com/skippit/search/SitemapResponse.java
# covers: GET /api/search/sitemap
# expects: an anonymous caller gets the ids of the active skippers and of the active yachts, also of those with no price on any day (SearchRest.java: getSitemap; SkipperService.java: findPublicIds; YachtService.java: findPublicIds) -> List public pages
# expects: a skipper or yacht that is a draft, pending, hidden or deleted is not listed (SkipperService.java: findPublicIds; YachtService.java: findPublicIds) -> List public pages
# expects: a skipper that stops being active leaves the list (SkipperService.java: findPublicIds) -> Hide a skipper

cleanup() {
  local ids
  ids=$(db "select p.id from skp_product p join skp_user u on u.id = p.user_fk where u.email = 'verify-search-sitemap-owner@example.test'")
  ids+=" $(db "select id from skp_yacht where name like 'verify-search-sitemap-%'")"
  [[ -z "${ids// /}" ]] || search-product --delete $ids
}
cleanup

step "List public pages" "An anonymous caller gets the active skipper and yacht, neither with any price, and none of the draft, pending, hidden or deleted ones."
account verify-search-sitemap-owner business > /dev/null
declare -A skipper yacht
for status in ACTIVE DRAFT PENDING HIDDEN DELETED; do
  skipper[$status]=$(search-product skipper verify-search-sitemap-owner --status "$status")
  yacht[$status]=$(search-product yacht "verify-search-sitemap-$status" --status "$status")
done
listed() { jq -c --argjson mine "$(jq -nc '[$ARGS.positional[]|tonumber]' --args "${@:3}")" ".$2 | map(select(. as \$id | \$mine | index(\$id)))" "$EVIDENCE/$1.json"; }
api GET /api/search/sitemap > "$EVIDENCE/sitemap.json"
test "$(listed sitemap skippers "${skipper[@]}")" = "[${skipper[ACTIVE]}]"
test "$(listed sitemap yachts "${yacht[@]}")" = "[${yacht[ACTIVE]}]"

step "Hide a skipper" "The active skipper becomes hidden; the next call no longer lists it."
db "update skp_product set status = 'HIDDEN' where id = ${skipper[ACTIVE]}" > /dev/null
api GET /api/search/sitemap > "$EVIDENCE/sitemap-hidden.json"
test "$(listed sitemap-hidden skippers "${skipper[@]}")" = "[]"
