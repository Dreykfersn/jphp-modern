<?php

class StackMapHolder
{
    protected function showPopup($e)
    {
        $menu = new UXContextMenu();
        $menu->items->clear();

        $clearItem = new UXMenuItem('none');
        $clearItem->on('action', function () {
            $this->applyValue('');
        });

        $menu->items->add($clearItem);
        $menu->items->add(UXMenuItem::createSeparator());

        $project = Ide::project();

        if ($project && $project->hasBehaviour('GuiFrameworkProjectBehaviour')) {
            $behaviour = $project->getBehaviour('GuiFrameworkProjectBehaviour');
            $manager = $behaviour->getSpriteManager();

            foreach ($manager->getSprites() as $name => $spec) {
                $item = new UXMenuItem($name);
                $image = Ide::get()->getImage($manager->getSpritePreview($name));

                if ($image) {
                    $image->preserveRatio = true;
                    $image->size = [16, 16];
                }

                $item->graphic = $image;

                $item->on('action', function () use ($name) {
                    $this->applyValue($name);
                });

                $menu->items->add($item);
            }

            $menu->items->add(UXMenuItem::createSeparator());

            $addItem = new UXMenuItem('add', ico('plus16'));
            $addItem->on('action', function () {
                $command = new CreateGameSpriteProjectCommand();
                if ($name = $command->onExecute()) {
                    $this->applyValue($name);
                }
            });

            $menu->items->add($addItem);
        }

        $menu->show($e->sender->form, $e->screenX, $e->screenY);
    }
}

return 'success';
