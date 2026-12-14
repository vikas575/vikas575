# Compare a release candidate with the deployed commit

A release dashboard needs to show which files a candidate adds or changes. GitHub's REST API accepts two commit SHAs in the order `BASE...HEAD`. Use the deployed revision as the base and the candidate as the head. Pinning both SHAs keeps the result reproducible as the branch moves.

## Try it

Run this read-only request against two commits in this public repository. It requires `curl` and `jq`.

```sh
deployed=d8fce43b0d42c51558fc578729af40dd448c2d89
candidate=3b76ccb39db7cc1630ae7766fc0b9200f58a898f
api=https://api.github.com/repos/vikas575/vikas575

curl -fsS "$api/compare/$deployed...$candidate" |
  jq '{status, ahead_by, behind_by, files: [.files[] | {status, filename}]}'
```

The response has `status: "ahead"`, `ahead_by: 2`, and `behind_by: 0`. The candidate includes two commits beyond the deployed revision. Its file list contains these additions.

| File | Change |
| --- | --- |
| `examples/spring-boot/WalletTransferRollback.java` | added |
| `examples/sql/find-overlapping-room-bookings.sql` | added |

## Check the direction

Keep the same command and change the two revisions in the URL.

| Comparison | Status | Ahead by | Behind by | Files |
| --- | --- | ---: | ---: | ---: |
| `$deployed...$candidate` | `ahead` | 2 | 0 | 2 |
| `$candidate...$candidate` | `identical` | 0 | 0 | 0 |
| `$candidate...$deployed` | `behind` | 0 | 2 | 0 |

The file list describes changes from the common ancestor to the head. In the reversed request, the head **is** the common ancestor. That explains the empty file list even though the revisions differ. A dashboard can distinguish that case from an identical revision by reading `status`.
