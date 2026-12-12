# The website lists every public skipper and yacht page in its sitemap, whatever their dates.
# touches: src/main/java/com/skippit/search/SearchRest.java src/main/java/com/skippit/skipper/SkipperService.java src/main/java/com/skippit/yacht/YachtService.java src/main/java/com/skippit/skipper/SkipperRepository.java src/main/java/com/skippit/yacht/YachtRepository.java src/main/java/com/skippit/search/SitemapResponse.java
# covers: GET /api/search/sitemap
# expects: an anonymous caller gets the ids of the active skippers and of the active yachts, also of those with no price on any day (SearchRest.java: getSitemap; SkipperService.java: findPublicIds; YachtService.java: findPublicIds) -> List public pages
# expects: a skipper or yacht that is a draft, pending, hidden or deleted, or a yacht held as a suspected duplicate, is not listed (SkipperService.java: findPublicIds; YachtService.java: findPublicIds; YachtRepository.java: findPublishedIds) -> List public pages

cleanup() {
  local ids
  ids=$(db "select p.id from skp_product p join skp_user u on u.id = p.user_fk where u.email = 'verify-search-sitemap-owner@example.test'")
  ids+=" $(yacht named 'verify-search-sitemap-%')"
  [[ -z "${ids// /}" ]] || search-product --delete $ids
}
cleanup

step "List public pages" "An anonymous caller gets the active skipper and yacht, neither with any price, and none of the draft, pending, hidden, deleted or held ones."
account verify-search-sitemap-owner business > /dev/null
declare -A skipper yacht
for status in ACTIVE DRAFT PENDING HIDDEN DELETED; do
  skipper[$status]=$(search-product skipper verify-search-sitemap-owner --status "$status")
  yacht[$status]=$(search-product yacht "verify-search-sitemap-$status" --status "$status")
done
held=$(search-product yacht verify-search-sitemap-HELD --status ACTIVE)
db "update skp_yacht set review = 'SUSPECTED_DUPLICATE' where id = $held" > /dev/null
listed() { jq -c --argjson mine "$(jq -nc '[$ARGS.positional[]|tonumber]' --args "${@:2}")" ".$1 | map(select(. as \$id | \$mine | index(\$id)))" "$EVIDENCE/sitemap.json"; }
api GET /api/search/sitemap > "$EVIDENCE/sitemap.json"
test "$(listed skippers "${skipper[@]}")" = "[${skipper[ACTIVE]}]"
test "$(listed yachts "${yacht[@]}" "$held")" = "[${yacht[ACTIVE]}]"
