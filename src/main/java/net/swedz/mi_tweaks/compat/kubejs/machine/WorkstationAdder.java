package net.swedz.mi_tweaks.compat.kubejs.machine;

import com.google.common.collect.Lists;
import net.minecraft.resources.Identifier;

import java.util.List;

public final class WorkstationAdder
{
	private final List<Identifier> workstations = Lists.newArrayList();
	
	public WorkstationAdder add(Identifier... workstations)
	{
		this.workstations.addAll(Lists.newArrayList(workstations));
		return this;
	}
	
	public List<Identifier> get()
	{
		return workstations;
	}
}
