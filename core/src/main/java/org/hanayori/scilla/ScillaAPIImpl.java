package org.hanayori.scilla;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.hanayori.aster.component.Service;
import org.hanayori.scilla.api.IScillaAPI;
import org.hanayori.scilla.api.customitem.ICustomItemRegistry;

@Service
@RequiredArgsConstructor
public final class ScillaAPIImpl implements IScillaAPI {

    @Getter
    private final ICustomItemRegistry customItemRegistry;
}
