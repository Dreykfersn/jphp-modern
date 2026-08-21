<?php

class AttributeLabels
{
    const PRIMARY = 'primary';
}

#[Attribute(Attribute::TARGET_CLASS_CONSTANT | Attribute::IS_REPEATABLE)]
class ConstantMeta
{
    public array $payload;
    public string $label;

    public function __construct(array $payload, string $label)
    {
        $this->payload = $payload;
        $this->label = $label;
    }
}

class AttributedConstants
{
    #[ConstantMeta([1, 2, ['nested' => 3]], AttributeLabels::PRIMARY)]
    #[ConstantMeta([], AttributeLabels::PRIMARY)]
    const VALUE = 42;
}

$attributes = (new ReflectionClassConstant(AttributedConstants::class, 'VALUE'))->getAttributes();
echo count($attributes), ':', $attributes[0]->getTarget(), ':', $attributes[0]->isRepeated() ? 'repeat' : 'single', "\n";
$instance = $attributes[0]->newInstance();
echo count($instance->payload), ':', $instance->payload[2]['nested'], ':', $instance->label, "\n";
