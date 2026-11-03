package srpmixins.util.customphasemechanics;

public enum EnumSRPSaveDataMethod {

    SET_PHASE(HandledBy.BOTH),         //setEvolutionPhase
    GET_PHASE(HandledBy.BOTH),         //getEvolutionPhase

    ADD_POINTS(HandledBy.BOTH),        //setTotalKills
    GET_POINTS(HandledBy.BOTH),        //getTotalKills

    INC_ASSIMCOUNT(HandledBy.PLAYER),  //addNumberIDDataSpawn
    GET_ASSIMCOUNT(HandledBy.PLAYER),  //getNumberIDDataSpawn

    EVOLOCK_ISLOCKED(HandledBy.PLAYER),//checkParasiteID
    EVOLOCK_GET_LIST(HandledBy.PLAYER),//getLockedList
    EVOLOCK_RESET(HandledBy.PLAYER),   //resetLock

    MULTIPLE_PLAYER(HandledBy.PLAYER),
    MULTIPLE_CHUNK(HandledBy.CHUNK),
    MULTIPLE_BOTH(HandledBy.BOTH),

    SET_CANGAIN(HandledBy.PLAYER),     //setGaining
    SET_CANTLOSE(HandledBy.PLAYER),    //setLoss
    SET_COOLDOWN(HandledBy.PLAYER),    //setCooldown
    GET_CANGAIN(HandledBy.PLAYER),     //getCanGain
    GET_CANTLOSE(HandledBy.PLAYER),    //getCanLoss
    GET_COOLDOWN(HandledBy.PLAYER),    //getCooldown

    ;

    public final HandledBy handledByPlayer;

    EnumSRPSaveDataMethod(HandledBy handledByPlayer) {
        this.handledByPlayer = handledByPlayer;
    }

    public enum HandledBy {
        PLAYER,
        CHUNK,
        BOTH
    }
}
