export const getOption = (options, value) =>
  options.find((option) => option.value === value)

export const getOptionLabel = (options, value) =>
  getOption(options, value)?.label ?? "-"

export const getOptionType = (options, value) =>
  getOption(options, value)?.type ?? "info"
