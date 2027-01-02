#!/bin/bash

jq -r '
  .[]
  | select(
      .method=="setBlockModes"
      and any(.argsIn[]?.value[]?; . == "ECB")
    )
  | "Class: \(.javaClass), Method: \(.method), Block modes: \([.argsIn[]?.value[]?] | join(", "))"
' output.json > evaluation.txt
