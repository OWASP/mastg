# Compact Opengrep JSON for MASTG demo outputs.
# Usage: opengrep -c <rule>.yml <files> --json | jq -f utils/opengrep/demo-output.jq > output.json
#
# One object per finding, sorted by file and line:
#   rule     rule ID (without the "rules." prefix that comes from the rules/ folder)
#   path     scanned file
#   lines    "35", or "37-56" for a multi-line match
#   message  rule message
#   code     matched source lines, with their common indentation removed
#   vars     values captured by the rule's metavariables, cut to 80 characters
#            (omitted when there are none; $_ wildcards are never reported)

def dedent:
  split("\n") as $l
  | ([$l[] | select(test("\\S")) | match("^ *").length] | min // 0) as $n
  | [$l[] | .[$n:] | sub("\\s+$"; "")];

[ .results[]
  | ((.extra.metavars // {})
     | with_entries(select(.key | startswith("$_") | not)
                    | .value = (.value.abstract_content | if length > 80 then .[:77] + "..." else . end))) as $vars
  | { rule: (.check_id | sub("^rules\\."; "")),
      path,
      lines: (if .start.line == .end.line then "\(.start.line)" else "\(.start.line)-\(.end.line)" end),
      message: .extra.message,
      code: (.extra.lines | dedent) }
    + (if $vars == {} then {} else {vars: $vars} end)
]
| sort_by(.path, (.lines | split("-")[0] | tonumber), .rule)
