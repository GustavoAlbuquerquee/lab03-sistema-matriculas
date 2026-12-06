function Svg({ children, tamanho = 20, ...props }) {
  return (
    <svg
      width={tamanho}
      height={tamanho}
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      strokeWidth="1.75"
      strokeLinecap="round"
      strokeLinejoin="round"
      aria-hidden="true"
      focusable="false"
      {...props}
    >
      {children}
    </svg>
  )
}

export function IconeFechar(props) {
  return (
    <Svg {...props}>
      <path d="M6.5 6.5l11 11M17.5 6.5l-11 11" />
    </Svg>
  )
}

export function IconeErro(props) {
  return (
    <Svg {...props}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M12 7.75v5" />
      <path d="M12 16.25v.01" strokeWidth="2.25" />
    </Svg>
  )
}

export function IconeSucesso(props) {
  return (
    <Svg {...props}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M8.25 12.25l2.5 2.5 5-5.25" />
    </Svg>
  )
}

export function IconeInfo(props) {
  return (
    <Svg {...props}>
      <circle cx="12" cy="12" r="8.5" />
      <path d="M12 11v5" />
      <path d="M12 7.75v.01" strokeWidth="2.25" />
    </Svg>
  )
}

export function IconeSair(props) {
  return (
    <Svg {...props}>
      <path d="M14 4.5h3.5a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H14" />
      <path d="M9.5 8l-4 4 4 4" />
      <path d="M5.5 12h9.5" />
    </Svg>
  )
}

export function IconeMais(props) {
  return (
    <Svg {...props}>
      <path d="M12 5.5v13M5.5 12h13" />
    </Svg>
  )
}

export function IconeSeta(props) {
  return (
    <Svg {...props}>
      <path d="M6.5 9.5l5.5 5.5 5.5-5.5" />
    </Svg>
  )
}

export function IconeBusca(props) {
  return (
    <Svg {...props}>
      <circle cx="10.75" cy="10.75" r="6" />
      <path d="M15.25 15.25L19.5 19.5" />
    </Svg>
  )
}

export function Marca({ tamanho = 34 }) {
  return (
    <svg className="marca" width={tamanho} height={tamanho} viewBox="0 0 40 40" aria-hidden="true" focusable="false">
      <rect className="marca-fundo" x="1" y="1" width="38" height="38" rx="7" />
      <rect className="marca-ficha-tras" x="10" y="8" width="22" height="15" rx="1.5" transform="rotate(-6 21 15.5)" />
      <rect className="marca-ficha" x="8" y="13" width="24" height="17" rx="1.5" />
      <path className="marca-rubrica" d="M8 18h24" />
      <path className="marca-pauta" d="M11 22.5h18M11 26h12" />
      <circle className="marca-furo" cx="20" cy="28.25" r="1.1" />
    </svg>
  )
}

export function FichaEmBranco() {
  return (
    <svg className="ilustra" width="132" height="96" viewBox="0 0 132 96" aria-hidden="true" focusable="false">
      <g transform="rotate(-5 66 48)">
        <rect className="ilustra-sombra" x="22" y="14" width="92" height="62" rx="3" />
        <rect className="ilustra-ficha-tras" x="20" y="10" width="92" height="62" rx="3" />
      </g>
      <g className="ilustra-frente">
        <rect className="ilustra-ficha" x="16" y="22" width="96" height="64" rx="3" />
        <path className="ilustra-rubrica" d="M16 37h96" />
        <path className="ilustra-pauta" d="M24 47h80M24 56h80M24 65h80M24 74h52" />
        <path className="ilustra-cota" d="M24 30h18" />
        <circle className="ilustra-furo" cx="64" cy="80" r="2.5" />
      </g>
    </svg>
  )
}
