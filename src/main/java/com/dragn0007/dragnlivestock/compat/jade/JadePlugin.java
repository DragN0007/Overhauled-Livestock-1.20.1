package com.dragn0007.dragnlivestock.compat.jade;

import com.dragn0007.dragnlivestock.blocks.custom.AnimalCrate;
import com.dragn0007.dragnlivestock.blocks.custom.CheeseBase;
import com.dragn0007.dragnlivestock.blocks.custom.JerkyBase;
import com.dragn0007.dragnlivestock.compat.jade.block.AnimalCrateTooltipProvider;
import com.dragn0007.dragnlivestock.compat.jade.block.CheeseTooltipProvider;
import com.dragn0007.dragnlivestock.compat.jade.block.JerkyTooltipProvider;
import com.dragn0007.dragnlivestock.compat.jade.breed.*;
import com.dragn0007.dragnlivestock.compat.jade.gender.*;
import com.dragn0007.dragnlivestock.compat.jade.other.*;
import com.dragn0007.dragnlivestock.entities.bee.OBee;
import com.dragn0007.dragnlivestock.entities.camel.OCamel;
import com.dragn0007.dragnlivestock.entities.chicken.OChicken;
import com.dragn0007.dragnlivestock.entities.cow.OCow;
import com.dragn0007.dragnlivestock.entities.cow.moobloom.Moobloom;
import com.dragn0007.dragnlivestock.entities.cow.mooshroom.OMooshroom;
import com.dragn0007.dragnlivestock.entities.farm_goat.FarmGoat;
import com.dragn0007.dragnlivestock.entities.goat.OGoat;
import com.dragn0007.dragnlivestock.entities.horse.OHorse;
import com.dragn0007.dragnlivestock.entities.llama.OLlama;
import com.dragn0007.dragnlivestock.entities.mule.OMule;
import com.dragn0007.dragnlivestock.entities.pig.OPig;
import com.dragn0007.dragnlivestock.entities.rabbit.ORabbit;
import com.dragn0007.dragnlivestock.entities.sheep.OSheep;
import com.dragn0007.dragnlivestock.entities.unicorn.Unicorn;
import com.dragn0007.dragnlivestock.entities.util.AbstractOMount;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class JadePlugin implements IWailaPlugin {

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.registerEntityComponent(new HoldShiftTooltip(), AbstractOMount.class);
        registration.registerEntityComponent(new HoldShiftTooltip(), OChicken.class);
        registration.registerEntityComponent(new HoldShiftTooltip(), OLlama.class);
        registration.registerEntityComponent(new HoldShiftTooltip(), OPig.class);
        registration.registerEntityComponent(new HoldShiftTooltip(), ORabbit.class);
        registration.registerEntityComponent(new HoldShiftTooltip(), OSheep.class);
        registration.registerEntityComponent(new HoldShiftTooltip(), OBee.class);

        registration.registerEntityComponent(new MountGenderTooltip(), AbstractOMount.class);
        registration.registerEntityComponent(new ChickenGenderTooltip(), OChicken.class);
        registration.registerEntityComponent(new LlamaGenderTooltip(), OLlama.class);
        registration.registerEntityComponent(new PigGenderTooltip(), OPig.class);
        registration.registerEntityComponent(new RabbitGenderTooltip(), ORabbit.class);
        registration.registerEntityComponent(new SheepGenderTooltip(), OSheep.class);

        registration.registerEntityComponent(new BeeSpeciesTooltip(), OBee.class);
        registration.registerEntityComponent(new CamelBreedTooltip(), OCamel.class);
        registration.registerEntityComponent(new ChickenBreedTooltip(), OChicken.class);
        registration.registerEntityComponent(new CowBreedTooltip(), OCow.class);
        registration.registerEntityComponent(new HorseBreedTooltip(), OHorse.class);
        registration.registerEntityComponent(new LlamaBreedTooltip(), OLlama.class);
        registration.registerEntityComponent(new MuleBreedTooltip(), OMule.class);
        registration.registerEntityComponent(new PigBreedTooltip(), OPig.class);
        registration.registerEntityComponent(new RabbitBreedTooltip(), ORabbit.class);
        registration.registerEntityComponent(new SheepBreedTooltip(), OSheep.class);
        registration.registerEntityComponent(new UnicornSpeciesTooltip(), Unicorn.class);
        registration.registerEntityComponent(new GoatBreedTooltip(), FarmGoat.class);
        registration.registerEntityComponent(new MoobloomBreedTooltip(), Moobloom.class);
        registration.registerEntityComponent(new MooshroomBreedTooltip(), OMooshroom.class);

        registration.registerBlockComponent(new CheeseTooltipProvider(), CheeseBase.class);
        registration.registerBlockComponent(new JerkyTooltipProvider(), JerkyBase.class);
        registration.registerBlockComponent(new AnimalCrateTooltipProvider(), AnimalCrate.class);

        registration.registerEntityComponent(new ChickenQualityTooltip(), OChicken.class);
        registration.registerEntityComponent(new CowQualityTooltip(), OCow.class);
        registration.registerEntityComponent(new FarmGoatQualityTooltip(), FarmGoat.class);
        registration.registerEntityComponent(new GoatQualityTooltip(), OGoat.class);
        registration.registerEntityComponent(new PigQualityTooltip(), OPig.class);
        registration.registerEntityComponent(new RabbitQualityTooltip(), ORabbit.class);
        registration.registerEntityComponent(new SheepQualityTooltip(), OSheep.class);

        registration.registerEntityComponent(new CowMilkableTooltip(), OCow.class);
        registration.registerEntityComponent(new RabbitShearTooltip(), ORabbit.class);
        registration.registerEntityComponent(new FarmGoatMilkableTooltip(), FarmGoat.class);
        registration.registerEntityComponent(new FarmGoatShearTooltip(), FarmGoat.class);
        registration.registerEntityComponent(new GoatMilkableTooltip(), OGoat.class);
        registration.registerEntityComponent(new GoatShearTooltip(), OGoat.class);
        registration.registerEntityComponent(new SheepMilkableTooltip(), OSheep.class);
        registration.registerEntityComponent(new SheepShearTooltip(), OSheep.class);
        registration.registerEntityComponent(new LlamaMilkableTooltip(), OLlama.class);
        registration.registerEntityComponent(new LlamaShearTooltip(), OLlama.class);
    }
}
