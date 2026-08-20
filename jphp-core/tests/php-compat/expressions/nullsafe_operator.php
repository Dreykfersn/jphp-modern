<?php

class NullsafeNode {
    public $value;
    public $child;

    public function __construct($value, $child = null) {
        $this->value = $value;
        $this->child = $child;
    }

    public function next($marker) {
        echo "next:$marker\n";
        return $this->child;
    }
}

function nullsafe_side_effect($label) {
    echo "side:$label\n";
    return $label;
}

$none = null;
echo ($none?->value === null ? 'null' : 'not-null'), "\n";

$suppressed = $none?->next(nullsafe_side_effect('suppressed'))->value;
echo ($suppressed === null ? 'suppressed-null' : 'wrong'), "\n";

$leaf = new NullsafeNode('leaf');
$root = new NullsafeNode('root', $leaf);
echo $root?->value, "\n";
echo $root?->next(nullsafe_side_effect('evaluated'))->value, "\n";
echo ($root?->child?->child?->value === null ? 'multi-null' : 'wrong'), "\n";

$nested = array($none?->next(nullsafe_side_effect('nested-suppressed')), 'tail');
echo ($nested[0] === null ? 'nested-null' : 'wrong'), ':', $nested[1], "\n";
